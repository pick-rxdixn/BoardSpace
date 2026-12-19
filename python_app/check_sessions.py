
from datetime import datetime, timedelta, timezone
from decimal import Decimal

from services.session_service import (
    get_sessions,
    get_session_by_id,
    get_active_sessions,
    calculate_session_cost,
    get_current_session_cost,
    get_next_booking,
    get_session_statistics
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка игровых сессий")
    print("=" * 60)

    sessions = get_sessions()

    print(f"\nВсего сессий: {len(sessions)}")

    for session in sessions:
        print(
            f"Сессия № {session['id']} | "
            f"Стол № {session['table_number']} | "
            f"{session['customer_name']} | "
            f"{session['status']} | "
            f"{session['current_cost']:.2f} руб."
        )

    active = get_active_sessions()

    print(f"\nАктивных сессий: {len(active)}")

    for session in active:
        assert session["status"] == "active"

        cost = get_current_session_cost(
            session["id"]
        )

        print(
            f"Стол № {session['table_number']}: "
            f"{cost:.2f} руб."
        )

    if sessions:
        session = get_session_by_id(
            sessions[0]["id"]
        )

        print("\nКарточка игровой сессии:")
        print(f"Клиент: {session['customer_name']}")
        print(f"Стол: {session['table_number']}")
        print(f"Гостей: {session['guest_count']}")
        print(f"Тариф: {session['hourly_rate']}")
        print(f"Статус: {session['status']}")

        booking = get_next_booking(
            session["table_id"]
        )

        print("\nБлижайшее бронирование:")

        if booking:
            print(booking["customer_name"])
            print(booking["start_at"])
        else:
            print("Нет предстоящих бронирований")

    start_at = datetime.now(timezone.utc)

    test_cases = [
        (60, "350", "350.00"),
        (90, "350", "525.00"),
        (150, "500", "1250.00"),
        (30, "200", "100.00"),
        (1, "350", "5.83"),
        (95, "350", "554.17")
    ]

    print("\nПроверка расчёта стоимости:")

    for minutes, rate, expected in test_cases:

        cost = calculate_session_cost(
            start_at,
            start_at + timedelta(minutes=minutes),
            Decimal(rate)
        )

        assert cost == Decimal(expected)

        print(
            f"{minutes} мин. | "
            f"{rate} руб./ч | "
            f"{cost} руб. — OK"
        )

    print("\nПроверка некорректного интервала:")

    try:
        calculate_session_cost(
            start_at,
            start_at - timedelta(minutes=30),
            Decimal("350")
        )
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    statistics = get_session_statistics()

    assert statistics["total_sessions"] == (
        statistics["active_sessions"]
        + statistics["completed_sessions"]
    )

    print("\nСтатистика игровых сессий:")
    print(f"Всего: {statistics['total_sessions']}")
    print(f"Активных: {statistics['active_sessions']}")
    print(f"Завершённых: {statistics['completed_sessions']}")
    print(f"Гостей сейчас: {statistics['current_guests']}")
    print(f"Всего гостей: {statistics['total_guests']}")
    print(f"Игровых часов: {statistics['total_hours']:.2f}")
    print(f"Выручка: {statistics['total_revenue']:.2f}")
    print(
        f"Средний чек: "
        f"{statistics['average_session_cost']:.2f}"
    )

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
