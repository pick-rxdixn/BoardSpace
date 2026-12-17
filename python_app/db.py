
import psycopg
from psycopg.rows import dict_row

from config import DB_CONFIG


def get_connection():
    if not DB_CONFIG["password"]:
        raise ValueError(
            "Пароль базы данных не указан в файле .env"
        )

    return psycopg.connect(
        **DB_CONFIG,
        row_factory=dict_row
    )


def test_connection():

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute("""
                SELECT
                    current_database() AS database_name,
                    current_user AS username,
                    version() AS server_version
            """)

            return cursor.fetchone()


def fetch_all(query, params=None):

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(query, params)
            return cursor.fetchall()


def fetch_one(query, params=None):

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(query, params)
            return cursor.fetchone()


def execute_query(query, params=None):

    with get_connection() as connection:
        with connection.cursor() as cursor:
            cursor.execute(query, params)
            return cursor.rowcount
