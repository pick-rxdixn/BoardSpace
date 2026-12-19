
from decimal import Decimal

from services.sale_service import (
    PAYMENT_METHODS,
    get_sales,
    get_sale_by_id,
    get_sale_items,
    get_sellable_games,
    create_cart,
    add_to_cart,
    remove_from_cart,
    update_cart_quantity,
    clear_cart,
    calculate_cart_total,
    get_cart_items,
    get_cart_quantity,
    validate_sale_data,
    get_sales_statistics,
    get_payment_statistics,
    get_top_selling_games
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка системы продаж")
    print("=" * 60)

    sales = get_sales()

    print(f"\nВсего продаж: {len(sales)}")

    for sale in sales:
        print(
            f"Продажа № {sale['id']} | "
            f"{sale['customer_name']} | "
            f"{PAYMENT_METHODS[sale['payment_method']]} | "
            f"{sale['total_amount']:.2f} руб."
        )

    if sales:
        sale = get_sale_by_id(sales[0]["id"])

        print(f"\nСостав продажи № {sale['id']}:")

        items = get_sale_items(sale["id"])

        for item in items:
            print(
                f"{item['title']} | "
                f"{item['quantity']} шт. | "
                f"{item['subtotal']:.2f} руб."
            )

        assert sum(
            (item["subtotal"] for item in items),
            Decimal("0.00")
        ) == sale["total_amount"]

        print("Проверка итоговой суммы: OK")

    games = get_sellable_games()

    print(f"\nТоваров для продажи: {len(games)}")

    assert all(game["stock"] > 0 for game in games)

    if len(games) < 2:
        raise AssertionError(
            "Для проверки необходимо минимум два товара"
        )

    first_game = games[0]
    second_game = games[1]

    print("\nПроверка корзины:")

    cart = create_cart()

    assert cart == {}

    add_to_cart(cart, first_game["id"], 1)
    add_to_cart(cart, second_game["id"], 1)

    assert len(cart) == 2
    assert get_cart_quantity(cart) == 2

    expected_total = (
        first_game["price"]
        + second_game["price"]
    )

    assert calculate_cart_total(cart) == expected_total

    for item in get_cart_items(cart):
        print(
            f"{item['title']} | "
            f"{item['quantity']} шт. | "
            f"{item['subtotal']:.2f} руб."
        )

    print(
        f"Итого: "
        f"{calculate_cart_total(cart):.2f} руб."
    )

    print("Добавление товаров: OK")

    if first_game["stock"] >= 2:
        update_cart_quantity(
            cart,
            first_game["id"],
            2
        )

        assert get_cart_quantity(cart) == 3

        assert calculate_cart_total(cart) == (
            first_game["price"] * 2
            + second_game["price"]
        )

        print("Изменение количества: OK")

    remove_from_cart(cart, second_game["id"])

    assert len(cart) == 1

    print("Удаление товара: OK")

    validate_sale_data(cart, "card")

    print("Валидация продажи: OK")

    print("\nПроверка некорректных операций:")

    try:
        update_cart_quantity(
            cart,
            first_game["id"],
            first_game["stock"] + 1
        )
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка остатков не пройдена")

    try:
        validate_sale_data(cart, "invalid")
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка оплаты не пройдена")

    clear_cart(cart)

    assert cart == {}

    print("Очистка корзины: OK")

    try:
        validate_sale_data(cart, "cash")
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка пустой корзины не пройдена")

    statistics = get_sales_statistics()

    print("\nСтатистика продаж:")

    print(f"Продаж: {statistics['sales_count']}")
    print(f"Продано товаров: {statistics['total_quantity']}")
    print(f"Выручка: {statistics['total_revenue']:.2f}")
    print(f"Средний чек: {statistics['average_check']:.2f}")
    print(f"Максимальный чек: {statistics['maximum_check']:.2f}")

    print("\nСтатистика по способам оплаты:")

    for payment in get_payment_statistics():
        print(
            f"{PAYMENT_METHODS[payment['payment_method']]} | "
            f"{payment['sales_count']} продаж | "
            f"{payment['total_revenue']:.2f} руб."
        )

    print("\nНаиболее продаваемые игры:")

    for game in get_top_selling_games(5):
        print(
            f"{game['title']} | "
            f"{game['sold_quantity']} шт. | "
            f"{game['total_revenue']:.2f} руб."
        )

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
