
from decimal import Decimal

from db import fetch_all, fetch_one, get_connection


PAYMENT_METHODS = {
    "cash": "Наличные",
    "card": "Банковская карта",
    "sbp": "Система быстрых платежей"
}


def get_sales(
    search="",
    payment_method=None,
    start_at=None,
    end_at=None,
    customer_id=None
):
    query = """
        SELECT *
        FROM v_sales
        WHERE 1 = 1
    """

    params = []

    if search.strip():
        pattern = f"%{search.strip()}%"

        query += """
            AND (
                customer_name ILIKE %s
                OR CAST(id AS TEXT) ILIKE %s
            )
        """

        params.extend([pattern, pattern])

    if payment_method is not None:
        if payment_method not in PAYMENT_METHODS:
            raise ValueError("Некорректный способ оплаты")

        query += " AND payment_method = %s"
        params.append(payment_method)

    if start_at is not None:
        query += " AND sold_at >= %s"
        params.append(start_at)

    if end_at is not None:
        query += " AND sold_at < %s"
        params.append(end_at)

    if customer_id is not None:
        query += " AND customer_id = %s"
        params.append(customer_id)

    query += " ORDER BY sold_at DESC, id DESC"

    return fetch_all(query, params)


def get_sale_by_id(sale_id):

    return fetch_one("""
        SELECT *
        FROM v_sales
        WHERE id = %s
    """, (sale_id,))


def get_sale_items(sale_id):

    return fetch_all("""
        SELECT *
        FROM v_sale_details
        WHERE sale_id = %s
        ORDER BY id
    """, (sale_id,))


def get_sellable_games(search="", category_id=None):

    query = """
        SELECT
            id,
            title,
            category,
            category_id,
            price,
            stock
        FROM v_game_catalog
        WHERE is_active = TRUE
            AND stock > 0
    """

    params = []

    if search.strip():
        query += " AND title ILIKE %s"
        params.append(f"%{search.strip()}%")

    if category_id is not None:
        query += " AND category_id = %s"
        params.append(category_id)

    query += " ORDER BY title"

    return fetch_all(query, params)


def create_cart():
    return {}


def add_to_cart(cart, game_id, quantity=1):
    if type(game_id) is not int or game_id <= 0:
        raise ValueError("Некорректный товар")

    if type(quantity) is not int or quantity <= 0:
        raise ValueError("Некорректное количество")

    game = fetch_one("""
        SELECT id, title, price, stock, is_active
        FROM games
        WHERE id = %s
    """, (game_id,))

    if game is None:
        raise ValueError("Товар не найден")

    if not game["is_active"]:
        raise ValueError("Товар неактивен")

    current_quantity = (
        cart[game_id]["quantity"]
        if game_id in cart else 0
    )

    new_quantity = current_quantity + quantity

    if new_quantity > game["stock"]:
        raise ValueError(
            f"Недостаточно товара. "
            f"В наличии: {game['stock']} шт."
        )

    cart[game_id] = {
        "game_id": game_id,
        "title": game["title"],
        "quantity": new_quantity,
        "unit_price": game["price"]
    }

    return cart


def remove_from_cart(cart, game_id):

    if game_id not in cart:
        raise ValueError("Товар отсутствует в корзине")

    del cart[game_id]

    return cart


def update_cart_quantity(cart, game_id, quantity):

    if game_id not in cart:
        raise ValueError("Товар отсутствует в корзине")

    if type(quantity) is not int or quantity < 0:
        raise ValueError("Некорректное количество")

    if quantity == 0:
        return remove_from_cart(cart, game_id)

    game = fetch_one("""
        SELECT title, stock, price, is_active
        FROM games
        WHERE id = %s
    """, (game_id,))

    if game is None or not game["is_active"]:
        raise ValueError("Товар недоступен")

    if quantity > game["stock"]:
        raise ValueError(
            f"В наличии только {game['stock']} шт."
        )

    cart[game_id]["title"] = game["title"]
    cart[game_id]["quantity"] = quantity
    cart[game_id]["unit_price"] = game["price"]

    return cart


def clear_cart(cart):

    cart.clear()

    return cart


def calculate_cart_total(cart):

    return sum(
        (
            item["unit_price"] * item["quantity"]
            for item in cart.values()
        ),
        Decimal("0.00")
    )


def get_cart_items(cart):

    return [
        {
            **item,
            "subtotal": (
                item["unit_price"] * item["quantity"]
            )
        }
        for item in cart.values()
    ]


def get_cart_quantity(cart):

    return sum(
        item["quantity"]
        for item in cart.values()
    )


def validate_sale_data(
    cart,
    payment_method,
    customer_id=None
):

    if not isinstance(cart, dict) or not cart:
        raise ValueError("Корзина пуста")

    if payment_method not in PAYMENT_METHODS:
        raise ValueError("Некорректный способ оплаты")

    if customer_id is not None:
        if type(customer_id) is not int or customer_id <= 0:
            raise ValueError("Некорректный клиент")

    for game_id, item in cart.items():

        if type(game_id) is not int or game_id <= 0:
            raise ValueError("Некорректный товар")

        if not isinstance(item, dict):
            raise ValueError("Некорректная позиция корзины")

        if item.get("game_id") != game_id:
            raise ValueError("Некорректный идентификатор")

        quantity = item.get("quantity")

        if (
            type(quantity) is not int
            or not 1 <= quantity <= 2147483647
        ):
            raise ValueError("Некорректное количество")

        price = item.get("unit_price")

        if (
            not isinstance(price, Decimal)
            or not price.is_finite()
            or price < 0
        ):
            raise ValueError("Некорректная цена")

    return True


def create_sale(
    cart,
    payment_method,
    customer_id=None,
    notes=None
):

    validate_sale_data(
        cart,
        payment_method,
        customer_id
    )

    notes = (notes or "").strip() or None

    with get_connection() as connection:
        with connection.cursor() as cursor:

            if customer_id is not None:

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

            sale_items = []

            for game_id in sorted(cart.keys()):

                item = cart[game_id]

                cursor.execute("""
                    SELECT
                        id,
                        title,
                        price,
                        stock,
                        is_active
                    FROM games
                    WHERE id = %s
                    FOR UPDATE
                """, (game_id,))

                game = cursor.fetchone()

                if game is None:
                    raise ValueError("Товар не найден")

                if not game["is_active"]:
                    raise ValueError(
                        f"Товар «{game['title']}» неактивен"
                    )

                if game["stock"] < item["quantity"]:
                    raise ValueError(
                        f"Недостаточно товара "
                        f"«{game['title']}». "
                        f"В наличии: {game['stock']} шт."
                    )

                if game["price"] != item["unit_price"]:
                    raise ValueError(
                        f"Цена товара «{game['title']}» "
                        f"изменилась. Обновите корзину"
                    )

                sale_items.append({
                    "game_id": game_id,
                    "title": game["title"],
                    "quantity": item["quantity"],
                    "unit_price": game["price"]
                })

            cursor.execute("""
                INSERT INTO sales (
                    customer_id,
                    payment_method,
                    notes
                )
                VALUES (%s, %s, %s)
                RETURNING id, sold_at
            """, (
                customer_id,
                payment_method,
                notes
            ))

            sale = cursor.fetchone()
            sale_id = sale["id"]

            for item in sale_items:

                cursor.execute("""
                    INSERT INTO sale_items (
                        sale_id,
                        game_id,
                        quantity,
                        unit_price
                    )
                    VALUES (%s, %s, %s, %s)
                """, (
                    sale_id,
                    item["game_id"],
                    item["quantity"],
                    item["unit_price"]
                ))

                cursor.execute("""
                    UPDATE games
                    SET stock = stock - %s
                    WHERE id = %s
                        AND stock >= %s
                """, (
                    item["quantity"],
                    item["game_id"],
                    item["quantity"]
                ))

                if cursor.rowcount != 1:
                    raise ValueError(
                        "Не удалось списать товар"
                    )

            cursor.execute("""
                SELECT
                    COALESCE(SUM(subtotal), 0)
                        AS total_amount,
                    COALESCE(SUM(quantity), 0)
                        AS total_quantity
                FROM sale_items
                WHERE sale_id = %s
            """, (sale_id,))

            totals = cursor.fetchone()

            result = {
                "id": sale_id,
                "sold_at": sale["sold_at"],
                "customer_id": customer_id,
                "payment_method": payment_method,
                "items_count": len(sale_items),
                "total_quantity": totals["total_quantity"],
                "total_amount": totals["total_amount"]
            }

    clear_cart(cart)

    return result


def get_sales_statistics():
   
    return fetch_one("""
        SELECT
            COUNT(*) AS sales_count,

            COALESCE(
                SUM(total_amount), 0
            ) AS total_revenue,

            COALESCE(
                SUM(total_quantity), 0
            ) AS total_quantity,

            COALESCE(
                ROUND(AVG(total_amount), 2), 0
            ) AS average_check,

            COALESCE(
                MAX(total_amount), 0
            ) AS maximum_check,

            COUNT(*) FILTER (
                WHERE customer_id IS NOT NULL
            ) AS registered_customer_sales,

            COUNT(*) FILTER (
                WHERE customer_id IS NULL
            ) AS guest_sales

        FROM v_sales
    """)


def get_payment_statistics():

    return fetch_all("""
        SELECT
            payment_method,
            COUNT(*) AS sales_count,
            SUM(total_amount) AS total_revenue
        FROM v_sales
        GROUP BY payment_method
        ORDER BY total_revenue DESC
    """)


def get_top_selling_games(limit=10):
    if type(limit) is not int or limit <= 0:
        raise ValueError("Некорректное ограничение")

    return fetch_all("""
        SELECT
            g.id AS game_id,
            g.title,
            SUM(si.quantity) AS sold_quantity,
            SUM(si.subtotal) AS total_revenue
        FROM sale_items AS si
        JOIN games AS g
            ON si.game_id = g.id
        GROUP BY g.id, g.title
        ORDER BY
            sold_quantity DESC,
            total_revenue DESC,
            g.id
        LIMIT %s
    """, (limit,))
