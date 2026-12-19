
from datetime import date, timedelta
from decimal import Decimal
from tempfile import TemporaryDirectory
from pathlib import Path

from services.report_service import (
    validate_report_period,
    get_default_period,
    get_dashboard_statistics,
    get_financial_report,
    get_revenue_by_day,
    get_top_games_report,
    get_category_sales_report,
    get_payment_report,
    get_table_usage_report,
    get_attendance_report,
    get_booking_report,
    get_inventory_report,
    get_inventory_statistics,
    get_customer_activity_report,
    export_report_to_csv
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка отчётности")
    print("=" * 60)

    end_date = date.today()
    start_date = end_date - timedelta(days=30)

    print(
        f"\nПериод: {start_date} — {end_date}"
    )

    print(
        f"Период по умолчанию: "
        f"{get_default_period()}"
    )

    dashboard = get_dashboard_statistics()

    print("\nОбщая статистика:")

    for key, value in dashboard.items():
        print(f"{key}: {value}")

    finance = get_financial_report(
        start_date,
        end_date
    )

    assert finance["total_revenue"] == (
        finance["sales_revenue"]
        + finance["sessions_revenue"]
    )

    print("\nФинансовый отчёт:")

    for key, value in finance.items():
        print(f"{key}: {value}")

    revenue = get_revenue_by_day(
        start_date,
        end_date
    )

    expected_days = (
        end_date - start_date
    ).days + 1

    assert len(revenue) == expected_days

    assert sum(
        (row["total_revenue"] for row in revenue),
        Decimal("0.00")
    ) == finance["total_revenue"]

    print("\nДинамика выручки: OK")
    print(f"Дней в отчёте: {len(revenue)}")

    top_games = get_top_games_report(
        start_date,
        end_date,
        5
    )

    print("\nНаиболее продаваемые игры:")

    for game in top_games:
        print(
            f"{game['title']} | "
            f"{game['sold_quantity']} шт."
        )

    categories = get_category_sales_report(
        start_date,
        end_date
    )

    assert sum(
        (row["total_revenue"] for row in categories),
        Decimal("0.00")
    ) == finance["sales_revenue"]

    print("\nПродажи по категориям: OK")

    payments = get_payment_report(
        start_date,
        end_date
    )

    assert sum(
        (row["total_revenue"] for row in payments),
        Decimal("0.00")
    ) == finance["sales_revenue"]

    print("Способы оплаты: OK")

    tables = get_table_usage_report(
        start_date,
        end_date
    )

    assert sum(
        (row["total_revenue"] for row in tables),
        Decimal("0.00")
    ) == finance["sessions_revenue"]

    print("\nИспользование игровых столов:")

    for table in tables:
        print(
            f"Стол № {table['table_number']} | "
            f"{table['sessions_count']} сессий | "
            f"{table['total_hours']} ч."
        )

    attendance = get_attendance_report(
        start_date,
        end_date
    )

    assert len(attendance) == expected_days

    print("\nПосещаемость: OK")

    bookings = get_booking_report(
        start_date,
        end_date
    )

    assert bookings["total_bookings"] == (
        bookings["confirmed_bookings"]
        + bookings["completed_bookings"]
        + bookings["cancelled_bookings"]
    )

    print("Статистика бронирований: OK")

    inventory = get_inventory_report()
    inventory_stats = get_inventory_statistics()

    assert sum(
        row["stock"] for row in inventory
    ) == inventory_stats["total_stock"]

    assert sum(
        (row["stock_value"] for row in inventory),
        Decimal("0.00")
    ) == inventory_stats["total_stock_value"]

    print("Складская аналитика: OK")

    customers = get_customer_activity_report(
        start_date,
        end_date
    )

    for customer in customers:
        assert customer["total_spent"] == (
            customer["purchases_total"]
            + customer["sessions_total"]
        )

    print("Клиентская аналитика: OK")

    print("\nПроверка некорректного периода:")

    try:
        validate_report_period(
            end_date,
            start_date
        )
    except ValueError as error:
        print(f"Ошибка корректно обработана: {error}")
    else:
        raise AssertionError("Проверка не пройдена")

    print("\nПроверка экспорта CSV:")

    with TemporaryDirectory() as temp_dir:

        file_path = export_report_to_csv(
            revenue,
            Path(temp_dir) / "test_report.csv",
            {
                "report_date": "Дата",
                "sales_revenue": "Продажи",
                "sessions_revenue": "Игровая зона",
                "total_revenue": "Общая выручка"
            }
        )

        assert file_path.exists()

        content = file_path.read_text(
            encoding="utf-8-sig"
        )

        assert content.startswith(
            "Дата;Продажи;Игровая зона;Общая выручка"
        )

        assert len(
            content.splitlines()
        ) == expected_days + 1

        print("Экспорт CSV: OK")

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
