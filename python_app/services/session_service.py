
from datetime import datetime, timezone
from decimal import Decimal

from psycopg.errors import UniqueViolation

from db import fetch_all, fetch_one, get_connection
from services.booking_service import calculate_booking_cost


SESSION_SELECT = """
    SELECT
        s.*,
        t.table_number,
        t.capacity,
        COALESCE(
            c.full_name,
            'Гость'
        ) AS customer_name,

        EXTRACT(
            EPOCH FROM (
                COALESCE(s.end_at, CURRENT_TIMESTAMP)
                - s.start_at
            )
        ) / 60 AS duration_minutes,

        CASE
            WHEN s.status = 'active' THEN
                ROUND(
                    EXTRACT(
                        EPOCH FROM (
                            CURRENT_TIMESTAMP - s.start_at
                        )
                    ) / 3600 * s.hourly_rate,
                    2
                )
            ELSE s.total
        END AS current_cost

    FROM sessions AS s

    JOIN game_tables AS t
        ON s.table_id = t.id

    LEFT JOIN customers AS c
        ON s.customer_id = c.id
"""


def get_sessions(
    search="",
    status=None,
    table_id=None,
    start_at=None,
    end_at=None
):

    query = SESSION_SELECT + " WHERE 1 = 1"
    params = []

    if search.strip():
        pattern = f"%{search.strip()}%"

        query += """
            AND (
                COALESCE(c.full_name, 'Гость') ILIKE %s
                OR c.phone ILIKE %s
            )
        """

        params.extend([pattern, pattern])

    if status is not None:
        if status not in ("active", "completed"):
            raise ValueError("Некорректный статус сессии")

        query += " AND s.status = %s"
        params.append(status)

    if table_id is not None:
        query += " AND s.table_id = %s"
        params.append(table_id)

    if start_at is not None:
        query += """
            AND COALESCE(
                s.end_at, CURRENT_TIMESTAMP
            ) > %s
        """
        params.append(start_at)

    if end_at is not None:
        query += " AND s.start_at < %s"
        params.append(end_at)

    query += " ORDER BY s.start_at DESC"

    return fetch_all(query, params)


def get_session_by_id(session_id):

    query = SESSION_SELECT + " WHERE s.id = %s"

    return fetch_one(query, (session_id,))


def get_active_sessions():

    return get_sessions(status="active")


def calculate_session_cost(
    start_at,
    end_at,
    hourly_rate
):

    return calculate_booking_cost(
        start_at,
        end_at,
        hourly_rate
    )


def get_current_session_cost(session_id):
    session = get_session_by_id(session_id)

    if session is None:
        raise ValueError("Игровая сессия не найдена")

    if session["status"] == "completed":
        return session["total"]

    now = datetime.now(timezone.utc)

    if now <= session["start_at"]:
        return Decimal("0.00")

    return calculate_session_cost(
        session["start_at"],
        now,
        session["hourly_rate"]
    )


def _lock_table(cursor, table_id):

    cursor.execute("""
        SELECT *
        FROM game_tables
        WHERE id = %s
        FOR UPDATE
    """, (table_id,))

    table = cursor.fetchone()

    if table is None:
        raise ValueError("Игровой стол не найден")

    return table


def _check_session_constraints(
    cursor,
    table,
    customer_id,
    guest_count,
    start_at,
    exclude_booking_id=None
):

    if not table["is_active"]:
        raise ValueError("Игровой стол неактивен")

    if type(guest_count) is not int or guest_count <= 0:
        raise ValueError("Некорректное количество гостей")

    if guest_count > table["capacity"]:
        raise ValueError(
            f"Стол рассчитан максимум на "
            f"{table['capacity']} гостей"
        )

    if customer_id is not None:
        if type(customer_id) is not int or customer_id <= 0:
            raise ValueError("Некорректный клиент")

        cursor.execute("""
            SELECT id, is_active
            FROM customers
            WHERE id = %s
            FOR SHARE
        """, (customer_id,))

        customer = cursor.fetchone()

        if customer is None:
            raise ValueError("Клиент не найден")

        if not customer["is_active"]:
            raise ValueError("Клиент деактивирован")

    cursor.execute("""
        SELECT id
        FROM sessions
        WHERE table_id = %s
            AND status = 'active'
    """, (table["id"],))

    if cursor.fetchone() is not None:
        raise ValueError("Игровой стол уже занят")

    query = """
        SELECT id
        FROM bookings
        WHERE table_id = %s
            AND status = 'confirmed'
            AND start_at <= %s
            AND end_at > %s
    """

    params = [
        table["id"],
        start_at,
        start_at
    ]

    if exclude_booking_id is not None:
        query += " AND id <> %s"
        params.append(exclude_booking_id)

    cursor.execute(query, params)

    if cursor.fetchone() is not None:
        raise ValueError(
            "На текущее время стол забронирован"
        )


def start_session(
    table_id,
    guest_count,
    customer_id=None
):
    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:

                table = _lock_table(cursor, table_id)

                start_at = datetime.now(timezone.utc)

                _check_session_constraints(
                    cursor,
                    table,
                    customer_id,
                    guest_count,
                    start_at
                )

                cursor.execute("""
                    INSERT INTO sessions (
                        customer_id,
                        table_id,
                        guest_count,
                        start_at,
                        hourly_rate
                    )
                    VALUES (%s, %s, %s, %s, %s)
                    RETURNING id
                """, (
                    customer_id,
                    table_id,
                    guest_count,
                    start_at,
                    table["hourly_rate"]
                ))

                return cursor.fetchone()["id"]

    except UniqueViolation as error:
        raise ValueError(
            "На выбранном столе уже есть активная сессия"
        ) from error


def start_session_from_booking(booking_id):

    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:

                cursor.execute("""
                    SELECT table_id
                    FROM bookings
                    WHERE id = %s
                """, (booking_id,))

                original = cursor.fetchone()

                if original is None:
                    raise ValueError(
                        "Бронирование не найдено"
                    )

                table = _lock_table(
                    cursor,
                    original["table_id"]
                )

                cursor.execute("""
                    SELECT *
                    FROM bookings
                    WHERE id = %s
                    FOR UPDATE
                """, (booking_id,))

                booking = cursor.fetchone()

                if booking is None:
                    raise ValueError(
                        "Бронирование не найдено"
                    )

                if booking["table_id"] != table["id"]:
                    raise ValueError(
                        "Бронирование было изменено. "
                        "Обновите данные"
                    )

                if booking["status"] != "confirmed":
                    raise ValueError(
                        "Бронирование не подтверждено"
                    )

                start_at = datetime.now(timezone.utc)

                if start_at < booking["start_at"]:
                    raise ValueError(
                        "Время бронирования ещё не наступило"
                    )

                if start_at >= booking["end_at"]:
                    raise ValueError(
                        "Время бронирования истекло"
                    )

                cursor.execute("""
                    SELECT id
                    FROM sessions
                    WHERE booking_id = %s
                """, (booking_id,))

                if cursor.fetchone() is not None:
                    raise ValueError(
                        "По бронированию уже создана сессия"
                    )

                _check_session_constraints(
                    cursor,
                    table,
                    booking["customer_id"],
                    booking["guest_count"],
                    start_at,
                    exclude_booking_id=booking_id
                )

                cursor.execute("""
                    INSERT INTO sessions (
                        booking_id,
                        customer_id,
                        table_id,
                        guest_count,
                        start_at,
                        hourly_rate
                    )
                    VALUES (%s, %s, %s, %s, %s, %s)
                    RETURNING id
                """, (
                    booking_id,
                    booking["customer_id"],
                    booking["table_id"],
                    booking["guest_count"],
                    start_at,
                    table["hourly_rate"]
                ))

                return cursor.fetchone()["id"]

    except UniqueViolation as error:
        raise ValueError(
            "Сессия уже существует или стол занят"
        ) from error


def get_next_booking(table_id):

    return fetch_one("""
        SELECT
            b.id,
            b.start_at,
            b.end_at,
            b.guest_count,
            c.full_name AS customer_name

        FROM bookings AS b

        JOIN customers AS c
            ON b.customer_id = c.id

        WHERE b.table_id = %s
            AND b.status = 'confirmed'
            AND b.start_at > CURRENT_TIMESTAMP

        ORDER BY b.start_at

        LIMIT 1
    """, (table_id,))


def finish_session(session_id):
    with get_connection() as connection:
        with connection.cursor() as cursor:

            cursor.execute("""
                SELECT table_id
                FROM sessions
                WHERE id = %s
            """, (session_id,))

            original = cursor.fetchone()

            if original is None:
                raise ValueError("Игровая сессия не найдена")

            _lock_table(
                cursor,
                original["table_id"]
            )

            cursor.execute("""
                SELECT *
                FROM sessions
                WHERE id = %s
                FOR UPDATE
            """, (session_id,))

            session = cursor.fetchone()

            if session is None:
                raise ValueError("Игровая сессия не найдена")

            if session["status"] != "active":
                raise ValueError(
                    "Игровая сессия уже завершена"
                )

            end_at = datetime.now(timezone.utc)

            total = calculate_session_cost(
                session["start_at"],
                end_at,
                session["hourly_rate"]
            )

            if total > Decimal("99999999.99"):
                raise ValueError(
                    "Стоимость превышает допустимое значение"
                )

            cursor.execute("""
                UPDATE sessions
                SET
                    end_at = %s,
                    total = %s,
                    status = 'completed'
                WHERE id = %s
            """, (
                end_at,
                total,
                session_id
            ))

            if session["booking_id"] is not None:
                cursor.execute("""
                    UPDATE bookings
                    SET status = 'completed'
                    WHERE id = %s
                        AND status = 'confirmed'
                """, (session["booking_id"],))

                if cursor.rowcount != 1:
                    raise ValueError(
                        "Некорректный статус бронирования"
                    )

            duration = (
                end_at.astimezone(timezone.utc)
                - session["start_at"].astimezone(timezone.utc)
            )

            return {
                "id": session_id,
                "table_id": session["table_id"],
                "start_at": session["start_at"],
                "end_at": end_at,
                "duration_minutes": (
                    duration.total_seconds() / 60
                ),
                "hourly_rate": session["hourly_rate"],
                "total": total
            }


def get_session_statistics():

    return fetch_one("""
        SELECT
            COUNT(*) AS total_sessions,

            COUNT(*) FILTER (
                WHERE status = 'active'
            ) AS active_sessions,

            COUNT(*) FILTER (
                WHERE status = 'completed'
            ) AS completed_sessions,

            COALESCE(
                SUM(guest_count) FILTER (
                    WHERE status = 'active'
                ), 0
            ) AS current_guests,

            COALESCE(
                SUM(guest_count) FILTER (
                    WHERE status = 'completed'
                ), 0
            ) AS total_guests,

            COALESCE(
                SUM(total) FILTER (
                    WHERE status = 'completed'
                ), 0
            ) AS total_revenue,

            COALESCE(
                SUM(
                    EXTRACT(
                        EPOCH FROM (end_at - start_at)
                    ) / 3600
                ) FILTER (
                    WHERE status = 'completed'
                ), 0
            ) AS total_hours,

            COALESCE(
                AVG(total) FILTER (
                    WHERE status = 'completed'
                ), 0
            ) AS average_session_cost

        FROM sessions
    """)
