
import re

from psycopg.errors import UniqueViolation
from db import fetch_all, fetch_one, execute_query


def get_customers(search="", active_only=True):

    query = """
        SELECT
            id,
            full_name,
            phone,
            email,
            is_active,
            created_at
        FROM customers
        WHERE 1 = 1
    """

    params = []

    if active_only:
        query += " AND is_active = TRUE"

    if search.strip():
        pattern = f"%{search.strip()}%"

        query += """
            AND (
                full_name ILIKE %s
                OR phone ILIKE %s
                OR email ILIKE %s
            )
        """

        params.extend([pattern, pattern, pattern])

    query += " ORDER BY full_name"

    return fetch_all(query, params)


def get_customer_by_id(customer_id):
    return fetch_one("""
        SELECT *
        FROM customers
        WHERE id = %s
    """, (customer_id,))


def normalize_phone(phone):

    phone = re.sub(r"[\s()-]", "", phone.strip())

    if re.fullmatch(r"8[0-9]{10}", phone):
        phone = "+7" + phone[1:]

    elif re.fullmatch(r"7[0-9]{10}", phone):
        phone = "+" + phone

    if not re.fullmatch(r"\+[0-9]{10,15}", phone):
        raise ValueError("Некорректный номер телефона")

    return phone


def validate_customer_data(data):

    full_name = " ".join(
        data.get("full_name", "").split()
    )

    if not full_name:
        raise ValueError("ФИО клиента не может быть пустым")

    if len(full_name) > 150:
        raise ValueError("ФИО клиента слишком длинное")

    phone = normalize_phone(data.get("phone", ""))

    email = (data.get("email") or "").strip().lower()

    if email:
        if len(email) > 254:
            raise ValueError("Email слишком длинный")

        if not re.fullmatch(
            r"[^@\s]+@[^@\s]+\.[^@\s]+", email
        ):
            raise ValueError("Некорректный email")
    else:
        email = None

    return {
        "full_name": full_name,
        "phone": phone,
        "email": email
    }


def add_customer(data):

    data = validate_customer_data(data)

    try:
        result = fetch_one("""
            INSERT INTO customers (
                full_name,
                phone,
                email
            )
            VALUES (%s, %s, %s)
            RETURNING id
        """, (
            data["full_name"],
            data["phone"],
            data["email"]
        ))

    except UniqueViolation as error:
        raise ValueError(
            "Клиент с таким телефоном или email уже существует"
        ) from error

    return result["id"]


def update_customer(customer_id, data):

    data = validate_customer_data(data)

    try:
        affected_rows = execute_query("""
            UPDATE customers
            SET
                full_name = %s,
                phone = %s,
                email = %s
            WHERE id = %s
        """, (
            data["full_name"],
            data["phone"],
            data["email"],
            customer_id
        ))

    except UniqueViolation as error:
        raise ValueError(
            "Телефон или email уже используется другим клиентом"
        ) from error

    if affected_rows == 0:
        raise ValueError("Клиент не найден")

    return True


def deactivate_customer(customer_id):

    affected_rows = execute_query("""
        UPDATE customers
        SET is_active = FALSE
        WHERE id = %s
    """, (customer_id,))

    if affected_rows == 0:
        raise ValueError("Клиент не найден")

    return True


def activate_customer(customer_id):

    affected_rows = execute_query("""
        UPDATE customers
        SET is_active = TRUE
        WHERE id = %s
    """, (customer_id,))

    if affected_rows == 0:
        raise ValueError("Клиент не найден")

    return True


def get_customer_sales(customer_id):

    return fetch_all("""
        SELECT *
        FROM sales
        WHERE customer_id = %s
        ORDER BY id DESC
    """, (customer_id,))


def get_customer_bookings(customer_id):
    return fetch_all("""
        SELECT
            b.*,
            t.table_number
        FROM bookings AS b
        JOIN game_tables AS t
            ON b.table_id = t.id
        WHERE b.customer_id = %s
        ORDER BY b.start_at DESC
    """, (customer_id,))


def get_customer_sessions(customer_id):

    return fetch_all("""
        SELECT
            s.*,
            t.table_number
        FROM sessions AS s
        JOIN game_tables AS t
            ON s.table_id = t.id
        WHERE s.customer_id = %s
        ORDER BY s.start_at DESC
    """, (customer_id,))


def get_customer_statistics(customer_id):

    result = fetch_one("""
        SELECT
            c.id,
            c.full_name,

            (
                SELECT COUNT(*)
                FROM sales
                WHERE customer_id = c.id
            ) AS sales_count,

            (
                SELECT COUNT(*)
                FROM bookings
                WHERE customer_id = c.id
            ) AS bookings_count,

            (
                SELECT COUNT(*)
                FROM sessions
                WHERE customer_id = c.id
                    AND status = 'completed'
            ) AS visits_count,

            (
                SELECT COALESCE(SUM(total), 0)
                FROM sessions
                WHERE customer_id = c.id
                    AND status = 'completed'
            ) AS gaming_expenses,

            (
                SELECT COALESCE(
                    SUM(
                        EXTRACT(EPOCH FROM (end_at - start_at))
                        / 3600
                    ), 0
                )
                FROM sessions
                WHERE customer_id = c.id
                    AND status = 'completed'
            ) AS gaming_hours

        FROM customers AS c
        WHERE c.id = %s
    """, (customer_id,))

    if result is None:
        raise ValueError("Клиент не найден")

    return result

