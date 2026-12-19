
from psycopg.errors import UniqueViolation

from db import (
    fetch_all,
    fetch_one,
    execute_query,
    get_connection
)


def get_play_games(
    search="",
    category_id=None,
    available_only=False,
    active_only=True
):

    query = """
        SELECT
            v.*,
            g.category_id
        FROM v_play_library AS v
        JOIN games AS g ON v.game_id = g.id
        WHERE 1 = 1
    """

    params = []

    if active_only:
        query += " AND v.is_active = TRUE"

    if search.strip():
        query += " AND v.title ILIKE %s"
        params.append(f"%{search.strip()}%")

    if category_id is not None:
        query += " AND g.category_id = %s"
        params.append(category_id)

    if available_only:
        query += " AND v.available_quantity > 0"

    query += " ORDER BY v.title"

    return fetch_all(query, params)


def get_play_game_by_id(play_game_id):

    return fetch_one("""
        SELECT *
        FROM v_play_library
        WHERE id = %s
    """, (play_game_id,))


def get_games_not_in_library():

    return fetch_all("""
        SELECT
            g.id,
            g.title,
            c.name AS category
        FROM games AS g
        JOIN categories AS c
            ON g.category_id = c.id
        WHERE g.is_active = TRUE
            AND NOT EXISTS (
                SELECT 1
                FROM play_games AS pg
                WHERE pg.game_id = g.id
            )
        ORDER BY g.title
    """)


def validate_play_game_data(data):

    game_id = data.get("game_id")
    quantity = data.get("quantity")
    unavailable = data.get("unavailable_quantity", 0)

    if type(game_id) is not int or game_id <= 0:
        raise ValueError("Необходимо выбрать игру")

    if type(quantity) is not int or quantity < 0:
        raise ValueError(
            "Количество должно быть целым "
            "неотрицательным числом"
        )

    if type(unavailable) is not int or unavailable < 0:
        raise ValueError(
            "Некорректное количество "
            "недоступных экземпляров"
        )

    if unavailable > quantity:
        raise ValueError(
            "Количество недоступных экземпляров "
            "не может превышать общее количество"
        )

    if quantity > 2147483647:
        raise ValueError("Превышено допустимое количество")

    return {
        "game_id": game_id,
        "quantity": quantity,
        "unavailable_quantity": unavailable,
        "notes": (data.get("notes") or "").strip() or None
    }


def _validate_amount(amount):

    if type(amount) is not int or not 1 <= amount <= 2147483647:
        raise ValueError(
            "Количество должно быть положительным "
            "целым числом в допустимом диапазоне"
        )


def add_play_game(data):

    data = validate_play_game_data(data)

    try:
        with get_connection() as connection:
            with connection.cursor() as cursor:

                cursor.execute("""
                    SELECT id, is_active
                    FROM games
                    WHERE id = %s
                    FOR SHARE
                """, (data["game_id"],))

                game = cursor.fetchone()

                if game is None:
                    raise ValueError("Игра не найдена")

                if not game["is_active"]:
                    raise ValueError("Игра неактивна")

                cursor.execute("""
                    INSERT INTO play_games (
                        game_id,
                        quantity,
                        unavailable_quantity,
                        notes
                    )
                    VALUES (%s, %s, %s, %s)
                    RETURNING id
                """, (
                    data["game_id"],
                    data["quantity"],
                    data["unavailable_quantity"],
                    data["notes"]
                ))

                return cursor.fetchone()["id"]

    except UniqueViolation as error:
        raise ValueError(
            "Эта игра уже присутствует в игровом фонде"
        ) from error


def increase_quantity(play_game_id, amount):

    _validate_amount(amount)

    result = fetch_one("""
        UPDATE play_games
        SET quantity = quantity + %s
        WHERE id = %s
            AND is_active = TRUE
            AND quantity::bigint + %s <= 2147483647
        RETURNING
            quantity,
            unavailable_quantity,
            quantity - unavailable_quantity
                AS available_quantity
    """, (
        amount,
        play_game_id,
        amount
    ))

    if result is None:
        raise ValueError(
            "Игра не найдена, неактивна "
            "или превышено допустимое количество"
        )

    return result


def decrease_quantity(
    play_game_id,
    amount,
    from_unavailable=False
):

    _validate_amount(amount)

    if from_unavailable:
        query = """
            UPDATE play_games
            SET
                quantity = quantity - %s,
                unavailable_quantity =
                    unavailable_quantity - %s
            WHERE id = %s
                AND is_active = TRUE
                AND unavailable_quantity >= %s
            RETURNING
                quantity,
                unavailable_quantity,
                quantity - unavailable_quantity
                    AS available_quantity
        """

        params = (
            amount,
            amount,
            play_game_id,
            amount
        )

    else:
        query = """
            UPDATE play_games
            SET quantity = quantity - %s
            WHERE id = %s
                AND is_active = TRUE
                AND quantity - unavailable_quantity >= %s
            RETURNING
                quantity,
                unavailable_quantity,
                quantity - unavailable_quantity
                    AS available_quantity
        """

        params = (
            amount,
            play_game_id,
            amount
        )

    result = fetch_one(query, params)

    if result is None:
        raise ValueError(
            "Недостаточно экземпляров для списания "
            "или игра неактивна"
        )

    return result


def mark_unavailable(play_game_id, amount=1):

    _validate_amount(amount)

    result = fetch_one("""
        UPDATE play_games
        SET unavailable_quantity =
            unavailable_quantity + %s
        WHERE id = %s
            AND is_active = TRUE
            AND quantity - unavailable_quantity >= %s
        RETURNING
            quantity,
            unavailable_quantity,
            quantity - unavailable_quantity
                AS available_quantity
    """, (
        amount,
        play_game_id,
        amount
    ))

    if result is None:
        raise ValueError(
            "Недостаточно доступных экземпляров "
            "или игра неактивна"
        )

    return result


def restore_availability(play_game_id, amount=1):
    _validate_amount(amount)

    result = fetch_one("""
        UPDATE play_games
        SET unavailable_quantity =
            unavailable_quantity - %s
        WHERE id = %s
            AND is_active = TRUE
            AND unavailable_quantity >= %s
        RETURNING
            quantity,
            unavailable_quantity,
            quantity - unavailable_quantity
                AS available_quantity
    """, (
        amount,
        play_game_id,
        amount
    ))

    if result is None:
        raise ValueError(
            "Недостаточно недоступных экземпляров "
            "или игра неактивна"
        )

    return result


def update_play_game_notes(play_game_id, notes):

    affected = execute_query("""
        UPDATE play_games
        SET notes = %s
        WHERE id = %s
    """, (
        (notes or "").strip() or None,
        play_game_id
    ))

    if affected == 0:
        raise ValueError("Игра не найдена")

    return True


def deactivate_play_game(play_game_id):

    affected = execute_query("""
        UPDATE play_games
        SET is_active = FALSE
        WHERE id = %s
    """, (play_game_id,))

    if affected == 0:
        raise ValueError("Игра не найдена")

    return True


def activate_play_game(play_game_id):

    affected = execute_query("""
        UPDATE play_games
        SET is_active = TRUE
        WHERE id = %s
    """, (play_game_id,))

    if affected == 0:
        raise ValueError("Игра не найдена")

    return True


def get_play_library_statistics():

    return fetch_one("""
        SELECT
            COUNT(*) AS games_count,

            COALESCE(
                SUM(quantity), 0
            ) AS total_quantity,

            COALESCE(
                SUM(available_quantity), 0
            ) AS available_quantity,

            COALESCE(
                SUM(unavailable_quantity), 0
            ) AS unavailable_quantity,

            COUNT(*) FILTER (
                WHERE available_quantity > 0
            ) AS available_games,

            COUNT(*) FILTER (
                WHERE unavailable_quantity > 0
            ) AS damaged_games,

            COUNT(*) FILTER (
                WHERE available_quantity = 0
            ) AS unavailable_games,

            COALESCE(
                ROUND(
                    SUM(available_quantity)::numeric
                    * 100
                    / NULLIF(SUM(quantity), 0),
                    2
                ), 0
            ) AS availability_percent

        FROM v_play_library
        WHERE is_active = TRUE
    """)
