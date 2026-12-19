
from datetime import date, timedelta
from decimal import Decimal
from pathlib import Path
from tempfile import TemporaryDirectory
from typing import Literal

from fastapi import APIRouter, Query
from fastapi.encoders import jsonable_encoder
from fastapi.responses import Response

from services.report_service import (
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


router = APIRouter(
    prefix="/reports",
    tags=["Reports"]
)


def success(data):

    return {
        "success": True,
        "data": jsonable_encoder(
            data,
            custom_encoder={
                Decimal: lambda value: format(value, "f")
            }
        )
    }


def resolve_period(start_date=None, end_date=None):

    if end_date is None:
        end_date = date.today()

    if start_date is None:
        start_date = end_date - timedelta(days=29)

    if start_date > end_date:
        raise ValueError(
            "Дата начала не может быть позже даты окончания"
        )

    return start_date, end_date


@router.get("/revenue")
def revenue_report(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_revenue_by_day(*period)
    )


@router.get("/summary")
def financial_summary(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_financial_report(*period)
    )


@router.get("/top-games")
def top_games_report(
    start_date: date | None = None,
    end_date: date | None = None,
    limit: int = Query(default=10, ge=1, le=100)
):

    period = resolve_period(start_date, end_date)

    return success(
        get_top_games_report(*period, limit=limit)
    )


@router.get("/categories")
def category_report(
    start_date: date | None = None,
    end_date: date | None = None
):
    period = resolve_period(start_date, end_date)

    return success(
        get_category_sales_report(*period)
    )


@router.get("/payments")
def payment_report(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_payment_report(*period)
    )


@router.get("/attendance")
def attendance_report(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_attendance_report(*period)
    )


@router.get("/tables")
def table_usage_report(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_table_usage_report(*period)
    )


@router.get("/bookings")
def booking_report(
    start_date: date | None = None,
    end_date: date | None = None
):
    period = resolve_period(start_date, end_date)

    return success(
        get_booking_report(*period)
    )


@router.get("/customers")
def customer_activity_report(
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    return success(
        get_customer_activity_report(*period)
    )


@router.get("/stock")
def inventory_report():
    return success(
        get_inventory_report()
    )


@router.get("/stock-summary")
def inventory_summary():
    return success(
        get_inventory_statistics()
    )


@router.get("/export/{report_type}")
def export_report(
    report_type: Literal[
        "revenue",
        "summary",
        "top-games",
        "categories",
        "payments",
        "attendance",
        "tables",
        "bookings",
        "customers",
        "stock",
        "stock-summary"
    ],
    start_date: date | None = None,
    end_date: date | None = None
):

    period = resolve_period(start_date, end_date)

    generators = {
        "revenue": lambda: get_revenue_by_day(*period),
        "summary": lambda: get_financial_report(*period),
        "top-games": lambda: get_top_games_report(
            *period, limit=100
        ),
        "categories": lambda: get_category_sales_report(*period),
        "payments": lambda: get_payment_report(*period),
        "attendance": lambda: get_attendance_report(*period),
        "tables": lambda: get_table_usage_report(*period),
        "bookings": lambda: get_booking_report(*period),
        "customers": lambda: get_customer_activity_report(*period),
        "stock": get_inventory_report,
        "stock-summary": get_inventory_statistics
    }

    rows = generators[report_type]()

    if isinstance(rows, dict):
        rows = [rows]

    if not rows:
        raise ValueError(
            "Нет данных для экспорта за выбранный период"
        )

    filename = f"boardspace_{report_type}.csv"

    with TemporaryDirectory() as directory:

        file_path = Path(directory) / filename

        export_report_to_csv(
            rows,
            file_path
        )

        content = file_path.read_bytes()

    return Response(
        content=content,
        media_type="text/csv; charset=utf-8",
        headers={
            "Content-Disposition":
                f'attachment; filename="{filename}"'
        }
    )
