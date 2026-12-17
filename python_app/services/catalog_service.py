
from decimal import Decimal, InvalidOperation

from db import fetch_all, fetch_one, execute_query


def get_categories():

    return fetch_all("""
        SELECT id, name, description
        FROM categories
        ORDER BY name
    """)


def get_games(
    search="",
    category_id=None,
    min_price=None,
    max_price=None,
    active_only=True
):
    query = """
        SELECT
            g.id,
            g.title,
            g.publisher,
            g.description,
            g.category_id,
            c.name AS category_name,
            g.min_players,
            g.max_players,
            g.min_age,
            g.duration_minutes,
            g.price,
            g.stock,
            g.is_active
        FROM games AS g
        JOIN categories AS c
            ON g.category_id = c.id
        WHERE 1 = 1
    """

    params = []

    if active_only:
        query += " AND g.is_active = TRUE"

    if search.strip():
        pattern = f"%{search.strip()}%"
        query += """
            AND (
                g.title ILIKE %s
                OR g.publisher ILIKE %s
            )
        """
        params.extend([pattern, pattern])

    if category_id is not None:
        query += " AND g.category_id = %s"
        params.append(category_id)

    if min_price is not None:
        query += " AND g.price >= %s"
        params.append(min_price)

    if max_price is not None:
        query += " AND g.price <= %s"
        params.append(max_price)

    query += " ORDER BY g.title"

    return fetch_all(query, params)


def get_game_by_id(game_id):
    return fetch_one("""
        SELECT
            g.*,
            c.name AS category_name
        FROM games AS g
        JOIN categories AS c
            ON g.category_id = c.id
        WHERE g.id = %s
    """, (game_id,))


def validate_game_data(data):

    if not data["title"].strip():
        raise ValueError("Название игры не может быть пустым")

    if len(data["title"].strip()) > 200:
        raise ValueError("Название слишком длинное")

    if data["category_id"] <= 0:
        raise ValueError("Необходимо выбрать категорию")

    if data["min_players"] <= 0:
        raise ValueError(
            "Минимальное количество игроков должно быть больше нуля"
        )

    if data["max_players"] < data["min_players"]:
        raise ValueError(
            "Максимальное количество игроков меньше минимального"
        )

    if data["min_age"] < 0:
        raise ValueError("Возраст не может быть отрицательным")

    if data["duration_minutes"] <= 0:
        raise ValueError(
            "Продолжительность игры должна быть больше нуля"
        )

    try:
        price = Decimal(str(data["price"]))
    except (InvalidOperation, ValueError):
        raise ValueError("Некорректная цена")

    if not price.is_finite() or price < 0:
        raise ValueError("Некорректная цена")

    if price > Decimal("99999999.99"):
        raise ValueError("Цена превышает допустимое значение")

    if data["stock"] < 0:
        raise ValueError(
            "Количество товара не может быть отрицательным"
        )

    return True


def add_game(data):

    validate_game_data(data)

    result = fetch_one("""
        INSERT INTO games (
            category_id,
            title,
            publisher,
            description,
            min_players,
            max_players,
            min_age,
            duration_minutes,
            price,
            stock
        )
        VALUES (
            %s, %s, %s, %s, %s,
            %s, %s, %s, %s, %s
        )
        RETURNING id
    """, (
        data["category_id"],
        data["title"].strip(),
        data.get("publisher"),
        data.get("description"),
        data["min_players"],
        data["max_players"],
        data["min_age"],
        data["duration_minutes"],
        Decimal(str(data["price"])),
        data["stock"]
    ))

    return result["id"]


def update_game(game_id, data):

    validate_game_data(data)

    affected_rows = execute_query("""
        UPDATE games
        SET
            category_id = %s,
            title = %s,
            publisher = %s,
            description = %s,
            min_players = %s,
            max_players = %s,
            min_age = %s,
            duration_minutes = %s,
            price = %s
        WHERE id = %s
    """, (
        data["category_id"],
        data["title"].strip(),
        data.get("publisher"),
        data.get("description"),
        data["min_players"],
        data["max_players"],
        data["min_age"],
        data["duration_minutes"],
        Decimal(str(data["price"])),
        game_id
    ))

    if affected_rows == 0:
        raise ValueError("Настольная игра не найдена")

    return True


def change_stock(game_id, quantity_change):

    if type(quantity_change) is not int:
        raise ValueError("Количество должно быть целым числом")

    if quantity_change == 0:
        raise ValueError("Изменение количества не может быть нулевым")

    result = fetch_one("""
        UPDATE games
        SET stock = stock + %s
        WHERE id = %s
            AND stock + %s >= 0
            AND is_active = TRUE
        RETURNING stock
    """, (
        quantity_change,
        game_id,
        quantity_change
    ))

    if result is None:
        raise ValueError(
            "Товар не найден, деактивирован "
            "или недостаточно товара на складе"
        )

    return result["stock"]


def deactivate_game(game_id):

    affected_rows = execute_query("""
        UPDATE games
        SET is_active = FALSE
        WHERE id = %s
    """, (game_id,))

    if affected_rows == 0:
        raise ValueError("Настольная игра не найдена")

    return True


def activate_game(game_id):

    affected_rows = execute_query("""
        UPDATE games
        SET is_active = TRUE
        WHERE id = %s
    """, (game_id,))

    if affected_rows == 0:
        raise ValueError("Настольная игра не найдена")

    return True
