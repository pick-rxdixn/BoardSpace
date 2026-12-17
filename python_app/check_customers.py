
from services.customer_service import (
    get_customers,
    get_customer_by_id,
    normalize_phone,
    validate_customer_data,
    get_customer_sales,
    get_customer_bookings,
    get_customer_sessions,
    get_customer_statistics
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка клиентской базы")
    print("=" * 60)

    customers = get_customers()

    print(f"\nАктивных клиентов: {len(customers)}")

    for customer in customers:
        print(
            customer["full_name"],
            customer["phone"]
        )

    print("\nПоиск по фамилии 'Иванов':")

    found = get_customers(search="Иванов")

    for customer in found:
        print(customer["full_name"])

    print("\nПроверка нормализации телефона:")

    phone = normalize_phone("8 (999) 123-45-67")

    assert phone == "+79991234567"

    print(phone)

    print("\nПроверка некорректного телефона:")

    try:
        normalize_phone("12345")
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    print("\nПроверка некорректного email:")

    try:
        validate_customer_data({
            "full_name": "Тестовый клиент",
            "phone": "+79991234567",
            "email": "incorrect-email"
        })
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    if found:
        customer_id = found[0]["id"]
        customer = get_customer_by_id(customer_id)

        print("\nКарточка клиента:")
        print(f"ФИО: {customer['full_name']}")
        print(f"Телефон: {customer['phone']}")
        print(f"Email: {customer['email']}")

        sales = get_customer_sales(customer_id)
        bookings = get_customer_bookings(customer_id)
        sessions = get_customer_sessions(customer_id)

        print("\nИстория клиента:")
        print(f"Продаж: {len(sales)}")
        print(f"Бронирований: {len(bookings)}")
        print(f"Игровых сессий: {len(sessions)}")

        stats = get_customer_statistics(customer_id)

        print("\nПерсональная статистика:")
        print(f"Покупок: {stats['sales_count']}")
        print(f"Бронирований: {stats['bookings_count']}")
        print(f"Посещений: {stats['visits_count']}")
        print(f"Часов: {stats['gaming_hours']:.2f}")
        print(
            f"Расходы на игровую зону: "
            f"{stats['gaming_expenses']:.2f} руб."
        )

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
