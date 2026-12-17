
from datetime import datetime, timedelta, timezone

from services.table_service import (
    get_tables,
    get_table_by_id,
    check_capacity,
    get_available_tables,
    validate_table_data,
    get_tables_statistics
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка игровых столов")
    print("=" * 60)

    tables = get_tables(active_only=False)

    status_names = {
        "available": "Свободен",
        "occupied": "Занят",
        "reserved": "Забронирован",
        "inactive": "Неактивен"
    }

    print("\nСписок игровых столов:")

    for table in tables:
        print(
            f"Стол № {table['table_number']} | "
            f"{table['capacity']} мест | "
            f"{table['hourly_rate']:.2f} руб./ч | "
            f"{status_names[table['status']]}"
        )

    print("\nПроверка вместимости:")

    active_tables = get_tables()

    if active_tables:
        table = get_table_by_id(active_tables[0]["id"])

        assert check_capacity(
            table["id"],
            table["capacity"]
        )

        print("Допустимое количество гостей: OK")

        try:
            check_capacity(
                table["id"],
                table["capacity"] + 1
            )
        except ValueError as error:
            print(f"Ошибка корректно обработана: {error}")
        else:
            raise AssertionError("Проверка не пройдена")

    print("\nПоиск свободных столов для 4 гостей:")

    start_at = datetime.now(timezone.utc) + timedelta(days=1)
    end_at = start_at + timedelta(hours=2)

    available = get_available_tables(
        start_at,
        end_at,
        guest_count=4
    )

    print(f"Начало: {start_at.astimezone()}")
    print(f"Окончание: {end_at.astimezone()}")

    for table in available:
        assert table["capacity"] >= 4
        assert table["is_active"]

        print(
            f"Стол № {table['table_number']} | "
            f"{table['capacity']} мест | "
            f"{table['hourly_rate']:.2f} руб./ч"
        )

    print(f"Подходящих столов: {len(available)}")

    print("\nПроверка некорректного интервала:")

    try:
        get_available_tables(end_at, start_at)
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    print("\nПроверка отрицательного тарифа:")

    try:
        validate_table_data({
            "table_number": 7,
            "capacity": 4,
            "hourly_rate": -100
        })
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    statistics = get_tables_statistics()

    assert statistics["active_tables"] == (
        statistics["available_tables"]
        + statistics["occupied_tables"]
        + statistics["reserved_tables"]
    )

    print("\nСтатистика игровой зоны:")
    print(f"Всего столов: {statistics['total_tables']}")
    print(f"Активных: {statistics['active_tables']}")
    print(f"Свободных: {statistics['available_tables']}")
    print(f"Занятых: {statistics['occupied_tables']}")
    print(f"Забронированных: {statistics['reserved_tables']}")
    print(f"Неактивных: {statistics['inactive_tables']}")
    print(f"Всего мест: {statistics['total_capacity']}")
    print(f"Свободных мест: {statistics['available_capacity']}")
    print(f"Занятость: {statistics['occupancy_percent']}%")

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
