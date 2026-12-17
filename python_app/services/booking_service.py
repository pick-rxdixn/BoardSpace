
from datetime import datetime, timezone
from decimal import Decimal, ROUND_HALF_UP

from psycopg.errors import ExclusionViolation

from db import fetch_all, fetch_one, get_connection


BOOKING_SELECT = """
    SELECT
        b.*,
        c.full_name AS customer_name,
        c.phone AS customer_phone,
        t.table_number,
        t.capacity,
        t.hourly_rate,

        ROUND(
            EXTRACT(EPOCH FROM (b.end_at - b.start_at))
            / 3600 * t.hourly_rate,
            2
        ) AS estimated_cost

    FROM bookings AS b

    JOIN customers AS c
        ON b.customer_id = c.id

    JOIN game_tables AS t
        ON b.table_id = t.id
"""


def get_bookings(
    search="",
    status=None,
    start_at=None,
    end_at=None,
    table_id=None
):

    query = BOOKING_SELECT + " WHERE 1 = 1"
    params = []

    if search.strip():
        pattern = f"%{search.strip()}%"

        query += """
            AND (
                c.full_name ILIKE %s
                OR c.phone ILIKE %s
            )
        """

        params.extend([pattern, pattern])

    if status is not None:
        if status not in (
            "confirmed", "completed", "cancelled"
        ):
            raise ValueError("Некорректный статус")

        query += " AND b.status = %s"
        params.append(status)

    if start_at is not None:
        query += " AND b.end_at > %s"
        params.append(start_at)

    if end_at is not None:
        query += " AND b.start_at < %s"
        params.append(end_at)

    if table_id is not None:
        query += " AND b.table_id = %s"
        params.append(table_id)

    query += " ORDER BY b.start_at DESC"

    return fetch_all(query, params)


def get_booking_by_id(booking_id):

    query = BOOKING_SELECT + " WHERE b.id = %s"

    return fetch_one(query, (booking_id,))


def calculate_booking_cost(start_at, end_at, hourly_rate):

    if not isinstance(start_at, datetime):
        raise ValueError("Некорректное время начала")

    if not isinstance(end_at, datetime):
        raise ValueError("Некорректное время окончания")

    if start_at.utcoffset() is None or end_at.utcoffset() is None:
        raise ValueError("Необходимо указать часовой пояс")

    duration = (
        end_at.astimezone(timezone.utc)
        - start_at.astimezone(timezone.utc)
    )

    if duration.total_seconds() <= 0:
        raise ValueError("Некорректный временной интервал")

    seconds = (
        Decimal(duration.days * 86400 + duration.seconds)
        + Decimal(duration.microseconds) / Decimal("1000000")
    )

    hours = seconds / Decimal("3600")
    rate = Decimal(str(hourly_rate))

    if not rate.is_finite() or rate <= 0:
        raise ValueError("Некорректный тариф")

    return (hours * rate).quantize(
        Decimal("0.01"),
        rounding=ROUND_HALF_UP
    )


def validate_booking_data(data):

    customer_id = data.get("customer_id")
    table_id = data.get("table_id")
    guest_count = data.get("guest_count")

    start_at = data.get("start_at")
    end_at = data.get("end_at")

    if type(customer_id) is not int or customer_id <= 0:
        raise ValueError("Необходимо выбрать клиента")

    if type(table_id) is not int or table_id <= 0:
        raise ValueError("Необходимо выбрать игровой стол")

    if type(guest_count) is not int or guest_count <= 0:
        raise ValueError("Некорректное количество гостей")

    if not isinstance(start_at, datetime):
        raise ValueError("Некорректное время начала")

    if not isinstance(end_at, datetime):
        raise ValueError("Некорректное время окончания")

    if start_at.utcoffset() is None or end_at.utcoffset() is None:
        raise ValueError(
            "Дата и время должны содержать часовой пояс"
        )

    start_at = start_at.astimezone(timezone.utc)
    end_at = end_at.astimezone(timezone.utc)

    if end_at <= start_at:
        raise ValueError(
            "Время окончания должно быть позже времени начала"
        )

    if start_at < datetime.now(timezone.utc):
        raise ValueError(
            "Нельзя создать бронирование на прошедшее время"
        )

    return {
        "customer_id": customer_id,
        "table_id": table_id,
        "guest_count": guest_count,
        "start_at": start_at,
        "end_at": end_at,
        "notes": (data.get("notes") or "").strip() or None
    }


def _check_booking_constraints(
    cursor,
    data,
    exclude_booking_id=None
):

    cursor.execute("""
        SELECT *
        FROM game_tables
        WHERE id = %s
        FOR UPDATE
    """, (data["table_id"],))

    table = cursor.fetchone()

    if table is None:
        raise ValueError("Игровой стол не найден")

    if not table["is_active"]:
        raise ValueError("Игровой стол неактивен")

    if data["guest_count"] > table["capacity"]:
        raise ValueError(
            f"Стол рассчитан максимум на "
            f"{table['capacity']} гостей"
        )

    cursor.execute("""
        SELECT id, is_active
        FROM customers
        WHERE id = %s
        FOR SHARE
    """, (data["customer_id"],))

    customer = cursor.fetchone()

    if customer is None:
        raise ValueError("Клиент не найден")

    if not customer["is_active"]:
        raise ValueError("Клиент деактивирован")

    if data["start_at"] < datetime.now(timezone.utc):
        raise ValueError("Время начала бронирования уже прошло")

    query = """
        SELECT id
        FROM bookings
        WHERE table_id = %s
            AND status = 'confirmed'
            AND start_at < %s
            AND end_at > %s
    """

    params = [
        data["table_id"],
        data["end_at"],
        data["start_at"]
    ]

    if exclude_booking_id is not None:
        query += " AND id <> %s"
        params.append(exclude_booking_id)

    cursor.execute(query, params)

    if cursor.fetchone() is not None:
        raise ValueError(
            "Стол уже забронирован на выбранное время"
        )

    cursor.execute("""
        SELECT id
        FROM sessions
        WHERE table_id = %s
            AND status = 'active'
            AND start_at < %s
    """, (
        data["table_id"],
        data["end_at"]
    ))

    if cursor.fetchone() is not None:
        raise ValueError(
            "На выбранном столе проводится игровая сессия"
        )

    return table


def add_booking(data):

    data = validate_booking_data(data)

    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:

                table = _check_booking_constraints(
                    cursor,
                    data
                )

                cursor.execute("""
                    INSERT INTO bookings (
                        customer_id,
                        table_id,
                        start_at,
                        end_at,
                        guest_count,
                        notes
                    )
                    VALUES (%s, %s, %s, %s, %s, %s)
                    RETURNING id
                """, (
                    data["customer_id"],
                    data["table_id"],
                    data["start_at"],
                    data["end_at"],
                    data["guest_count"],
                    data["notes"]
                ))

                booking_id = cursor.fetchone()["id"]

                estimated_cost = calculate_booking_cost(
                    data["start_at"],
                    data["end_at"],
                    table["hourly_rate"]
                )

                return {
                    "id": booking_id,
                    "estimated_cost": estimated_cost
                }

    except ExclusionViolation as error:
        raise ValueError(
            "Стол уже забронирован на выбранное время"
        ) from error


def update_booking(booking_id, data):
    data = validate_booking_data(data)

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
                    raise ValueError("Бронирование не найдено")

                table_ids = sorted({
                    original["table_id"],
                    data["table_id"]
                })

                for table_id in table_ids:
                    cursor.execute("""
                        SELECT id
                        FROM game_tables
                        WHERE id = %s
                        FOR UPDATE
                    """, (table_id,))

                    if cursor.fetchone() is None:
                        raise ValueError("Игровой стол не найден")

                cursor.execute("""
                    SELECT *
                    FROM bookings
                    WHERE id = %s
                    FOR UPDATE
                """, (booking_id,))

                booking = cursor.fetchone()

                if booking is None:
                    raise ValueError("Бронирование не найдено")

                if booking["table_id"] != original["table_id"]:
                    raise ValueError(
                        "Бронирование было изменено. "
                        "Обновите данные и повторите операцию"
                    )

                if booking["status"] != "confirmed":
                    raise ValueError(
                        "Редактировать можно только "
                        "подтверждённые бронирования"
                    )

                if booking["start_at"] <= datetime.now(timezone.utc):
                    raise ValueError(
                        "Время начала бронирования уже наступило"
                    )

                cursor.execute("""
                    SELECT id
                    FROM sessions
                    WHERE booking_id = %s
                """, (booking_id,))

                if cursor.fetchone() is not None:
                    raise ValueError(
                        "По бронированию уже создана игровая сессия"
                    )

                table = _check_booking_constraints(
                    cursor,
                    data,
                    exclude_booking_id=booking_id
                )

                cursor.execute("""
                    UPDATE bookings
                    SET
                        customer_id = %s,
                        table_id = %s,
                        start_at = %s,
                        end_at = %s,
                        guest_count = %s,
                        notes = %s
                    WHERE id = %s
                """, (
                    data["customer_id"],
                    data["table_id"],
                    data["start_at"],
                    data["end_at"],
                    data["guest_count"],
                    data["notes"],
                    booking_id
                ))

                return {
                    "id": booking_id,
                    "estimated_cost": calculate_booking_cost(
                        data["start_at"],
                        data["end_at"],
                        table["hourly_rate"]
                    )
                }

    except ExclusionViolation as error:
        raise ValueError(
            "Стол уже забронирован на выбранное время"
        ) from error


def cancel_booking(booking_id):

    with get_connection() as connection:
        with connection.cursor() as cursor:

            cursor.execute("""
                SELECT *
                FROM bookings
                WHERE id = %s
                FOR UPDATE
            """, (booking_id,))

            booking = cursor.fetchone()

            if booking is None:
                raise ValueError("Бронирование не найдено")

            if booking["status"] != "confirmed":
                raise ValueError(
                    "Отменить можно только "
                    "подтверждённое бронирование"
                )

            cursor.execute("""
                SELECT id
                FROM sessions
                WHERE booking_id = %s
            """, (booking_id,))

            if cursor.fetchone() is not None:
                raise ValueError(
                    "Нельзя отменить бронирование, "
                    "по которому создана игровая сессия"
                )

            cursor.execute("""
                UPDATE bookings
                SET status = 'cancelled'
                WHERE id = %s
            """, (booking_id,))

    return True


def get_booking_statistics():

    return fetch_one("""
        SELECT
            COUNT(*) AS total_bookings,

            COUNT(*) FILTER (
                WHERE status = 'confirmed'
            ) AS confirmed_bookings,

            COUNT(*) FILTER (
                WHERE status = 'completed'
            ) AS completed_bookings,

            COUNT(*) FILTER (
                WHERE status = 'cancelled'
            ) AS cancelled_bookings,

            COUNT(*) FILTER (
                WHERE status = 'confirmed'
                    AND start_at > CURRENT_TIMESTAMP
            ) AS upcoming_bookings,

            COUNT(*) FILTER (
                WHERE status = 'confirmed'
                    AND start_at <= CURRENT_TIMESTAMP
                    AND end_at > CURRENT_TIMESTAMP
            ) AS current_bookings,

            COUNT(*) FILTER (
                WHERE status = 'confirmed'
                    AND end_at <= CURRENT_TIMESTAMP
                    AND NOT EXISTS (
                        SELECT 1
                        FROM sessions AS s
                        WHERE s.booking_id = bookings.id
                    )
            ) AS expired_bookings

        FROM bookings
    """)
