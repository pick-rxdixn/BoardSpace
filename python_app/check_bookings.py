
from datetime import datetime, timedelta, timezone
from decimal import Decimal

from services.booking_service import (
    get_bookings,
    get_booking_by_id,
    calculate_booking_cost,
    validate_booking_data,
    get_booking_statistics
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка бронирований")
    print("=" * 60)

    bookings = get_bookings()

    print(f"\nВсего бронирований: {len(bookings)}")

    status_names = {
        "confirmed": "Подтверждено",
        "completed": "Завершено",
        "cancelled": "Отменено"
    }

    for booking in bookings:
        print(
            f"Бронь № {booking['id']} | "
            f"Стол № {booking['table_number']} | "
            f"{booking['customer_name']} | "
            f"{status_names[booking['status']]} | "
            f"{booking['estimated_cost']:.2f} руб."
        )

    print("\nПодтверждённые бронирования:")

    confirmed = get_bookings(status="confirmed")

    assert all(
        booking["status"] == "confirmed"
        for booking in confirmed
    )

    print(f"Количество: {len(confirmed)}")

    if bookings:
        booking = get_booking_by_id(bookings[0]["id"])

        print("\nКарточка бронирования:")
        print(f"Клиент: {booking['customer_name']}")
        print(f"Стол: {booking['table_number']}")
        print(f"Гостей: {booking['guest_count']}")
        print(f"Начало: {booking['start_at']}")
        print(f"Окончание: {booking['end_at']}")
        print(f"Стоимость: {booking['estimated_cost']:.2f}")

    start_at = (
        datetime.now(timezone.utc)
        + timedelta(days=1)
    )

    end_at = start_at + timedelta(hours=2)

    print("\nПроверка расчёта стоимости:")

    cost = calculate_booking_cost(
        start_at,
        end_at,
        Decimal("350.00")
    )

    assert cost == Decimal("700.00")

    print(f"2 часа по 350 руб./ч = {cost} руб. — OK")

    cost = calculate_booking_cost(
        start_at,
        start_at + timedelta(minutes=90),
        Decimal("350.00")
    )

    assert cost == Decimal("525.00")

    print(f"90 минут по 350 руб./ч = {cost} руб. — OK")

    data = {
        "customer_id": 1,
        "table_id": 3,
        "guest_count": 4,
        "start_at": start_at,
        "end_at": end_at
    }

    validate_booking_data(data)

    print("\nКорректные данные: OK")

    invalid_cases = [
        {
            **data,
            "guest_count": 0
        },
        {
            **data,
            "end_at": start_at - timedelta(hours=1)
        },
        {
            **data,
            "start_at": start_at - timedelta(days=2)
        },
        {
            **data,
            "customer_id": 0
        }
    ]

    print("\nПроверка некорректных данных:")

    for invalid_data in invalid_cases:
        try:
            validate_booking_data(invalid_data)
        except ValueError as error:
            print(f"Ошибка корректно обработана: {error}")
        else:
            raise AssertionError(
                "Проверка некорректных данных не пройдена"
            )

    statistics = get_booking_statistics()

    print("\nСтатистика бронирований:")

    print(f"Всего: {statistics['total_bookings']}")
    print(f"Подтверждено: {statistics['confirmed_bookings']}")
    print(f"Завершено: {statistics['completed_bookings']}")
    print(f"Отменено: {statistics['cancelled_bookings']}")
    print(f"Предстоящих: {statistics['upcoming_bookings']}")
    print(f"Текущих: {statistics['current_bookings']}")
    print(f"Истёкших: {statistics['expired_bookings']}")

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
