
from datetime import datetime
from decimal import Decimal, InvalidOperation

from psycopg.errors import UniqueViolation

from db import (
    fetch_all,
    fetch_one,
    execute_query,
    get_connection
)


def get_tables(active_only=True):

    query = """
        SELECT
            t.*,
            CASE
                WHEN NOT t.is_active THEN 'inactive'

                WHEN EXISTS (
                    SELECT 1
                    FROM sessions AS s
                    WHERE s.table_id = t.id
                        AND s.status = 'active'
                ) THEN 'occupied'

                WHEN EXISTS (
                    SELECT 1
                    FROM bookings AS b
                    WHERE b.table_id = t.id
                        AND b.status = 'confirmed'
                        AND b.start_at <= CURRENT_TIMESTAMP
                        AND b.end_at > CURRENT_TIMESTAMP
                ) THEN 'reserved'

                ELSE 'available'
            END AS status

        FROM game_tables AS t
        WHERE 1 = 1
    """

    if active_only:
        query += " AND t.is_active = TRUE"

    query += " ORDER BY t.table_number"

    return fetch_all(query)


def get_table_by_id(table_id):

    return fetch_one("""
        SELECT *
        FROM game_tables
        WHERE id = %s
    """, (table_id,))


def check_capacity(table_id, guest_count):

    if type(guest_count) is not int or guest_count <= 0:
        raise ValueError(
            "Количество гостей должно быть положительным целым числом"
        )

    table = get_table_by_id(table_id)

    if table is None:
        raise ValueError("Игровой стол не найден")

    if not table["is_active"]:
        raise ValueError("Игровой стол неактивен")

    if guest_count > table["capacity"]:
        raise ValueError(
            f"Стол рассчитан максимум на "
            f"{table['capacity']} гостей"
        )

    return True


def get_available_tables(start_at, end_at, guest_count=1):

    if not isinstance(start_at, datetime):
        raise ValueError("Некорректное время начала")

    if not isinstance(end_at, datetime):
        raise ValueError("Некорректное время окончания")

    if start_at.utcoffset() is None or end_at.utcoffset() is None:
        raise ValueError(
            "Дата и время должны содержать часовой пояс"
        )

    if end_at <= start_at:
        raise ValueError(
            "Время окончания должно быть позже времени начала"
        )

    if type(guest_count) is not int or guest_count <= 0:
        raise ValueError("Некорректное количество гостей")

    return fetch_all("""
        SELECT t.*
        FROM game_tables AS t

        WHERE t.is_active = TRUE
            AND t.capacity >= %s

            AND NOT EXISTS (
                SELECT 1
                FROM bookings AS b
                WHERE b.table_id = t.id
                    AND b.status = 'confirmed'
                    AND b.start_at < %s
                    AND b.end_at > %s
            )

            AND NOT EXISTS (
                SELECT 1
                FROM sessions AS s
                WHERE s.table_id = t.id
                    AND s.status = 'active'
                    AND s.start_at < %s
            )

        ORDER BY
            t.capacity,
            t.hourly_rate,
            t.table_number

    """, (
        guest_count,
        end_at,
        start_at,
        end_at
    ))


def validate_table_data(data):

    table_number = data.get("table_number")
    capacity = data.get("capacity")

    if type(table_number) is not int or table_number <= 0:
        raise ValueError(
            "Номер стола должен быть положительным целым числом"
        )

    if type(capacity) is not int or capacity <= 0:
        raise ValueError(
            "Вместимость должна быть положительным целым числом"
        )

    try:
        hourly_rate = Decimal(str(data["hourly_rate"]))
    except (InvalidOperation, ValueError, KeyError):
        raise ValueError("Некорректный почасовой тариф")

    if not hourly_rate.is_finite() or hourly_rate <= 0:
        raise ValueError("Тариф должен быть больше нуля")

    if hourly_rate > Decimal("99999999.99"):
        raise ValueError("Тариф превышает допустимое значение")

    if hourly_rate != hourly_rate.quantize(Decimal("0.01")):
        raise ValueError(
            "Тариф должен содержать не более двух знаков после запятой"
        )

    return {
        "table_number": table_number,
        "capacity": capacity,
        "hourly_rate": hourly_rate,
        "description": (
            data.get("description") or ""
        ).strip() or None
    }


def add_table(data):

    data = validate_table_data(data)

    try:
        result = fetch_one("""
            INSERT INTO game_tables (
                table_number,
                capacity,
                hourly_rate,
                description
            )
            VALUES (%s, %s, %s, %s)
            RETURNING id
        """, (
            data["table_number"],
            data["capacity"],
            data["hourly_rate"],
            data["description"]
        ))

    except UniqueViolation as error:
        raise ValueError(
            "Стол с таким номером уже существует"
        ) from error

    return result["id"]


def update_table(table_id, data):

    data = validate_table_data(data)

    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:

                cursor.execute("""
                    SELECT id
                    FROM game_tables
                    WHERE id = %s
                    FOR UPDATE
                """, (table_id,))

                if cursor.fetchone() is None:
                    raise ValueError("Игровой стол не найден")

                cursor.execute("""
                    SELECT EXISTS (
                        SELECT 1
                        FROM bookings
                        WHERE table_id = %s
                            AND status = 'confirmed'
                            AND end_at > CURRENT_TIMESTAMP
                            AND guest_count > %s

                        UNION ALL

                        SELECT 1
                        FROM sessions
                        WHERE table_id = %s
                            AND status = 'active'
                            AND guest_count > %s
                    ) AS has_conflicts
                """, (
                    table_id,
                    data["capacity"],
                    table_id,
                    data["capacity"]
                ))

                if cursor.fetchone()["has_conflicts"]:
                    raise ValueError(
                        "Новая вместимость не соответствует "
                        "существующим бронированиям или сессиям"
                    )

                cursor.execute("""
                    UPDATE game_tables
                    SET
                        table_number = %s,
                        capacity = %s,
                        hourly_rate = %s,
                        description = %s
                    WHERE id = %s
                """, (
                    data["table_number"],
                    data["capacity"],
                    data["hourly_rate"],
                    data["description"],
                    table_id
                ))

    except UniqueViolation as error:
        raise ValueError(
            "Стол с таким номером уже существует"
        ) from error

    return True


def deactivate_table(table_id):

    with get_connection() as connection:
        with connection.cursor() as cursor:

            cursor.execute("""
                SELECT id
                FROM game_tables
                WHERE id = %s
                FOR UPDATE
            """, (table_id,))

            if cursor.fetchone() is None:
                raise ValueError("Игровой стол не найден")

            cursor.execute("""
                SELECT EXISTS (
                    SELECT 1
                    FROM sessions
                    WHERE table_id = %s
                        AND status = 'active'
                ) AS has_session
            """, (table_id,))

            if cursor.fetchone()["has_session"]:
                raise ValueError(
                    "Нельзя деактивировать занятый стол"
                )

            cursor.execute("""
                SELECT EXISTS (
                    SELECT 1
                    FROM bookings
                    WHERE table_id = %s
                        AND status = 'confirmed'
                        AND end_at > CURRENT_TIMESTAMP
                ) AS has_bookings
            """, (table_id,))

            if cursor.fetchone()["has_bookings"]:
                raise ValueError(
                    "У стола имеются действующие бронирования"
                )

            cursor.execute("""
                UPDATE game_tables
                SET is_active = FALSE
                WHERE id = %s
            """, (table_id,))

    return True


def activate_table(table_id):

    affected_rows = execute_query("""
        UPDATE game_tables
        SET is_active = TRUE
        WHERE id = %s
    """, (table_id,))

    if affected_rows == 0:
        raise ValueError("Игровой стол не найден")

    return True


def get_tables_statistics():

    tables = get_tables(active_only=False)

    statistics = {
        "total_tables": len(tables),
        "active_tables": 0,
        "inactive_tables": 0,
        "available_tables": 0,
        "occupied_tables": 0,
        "reserved_tables": 0,
        "total_capacity": 0,
        "available_capacity": 0
    }

    for table in tables:
        status = table["status"]

        statistics[f"{status}_tables"] += 1

        if table["is_active"]:
            statistics["active_tables"] += 1
            statistics["total_capacity"] += table["capacity"]

        if status == "available":
            statistics["available_capacity"] += table["capacity"]

    if statistics["active_tables"] > 0:
        statistics["occupancy_percent"] = round(
            statistics["occupied_tables"]
            / statistics["active_tables"] * 100,
            2
        )
    else:
        statistics["occupancy_percent"] = 0

    return statistics
