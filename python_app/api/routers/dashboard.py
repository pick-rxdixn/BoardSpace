
from datetime import date, timedelta

from fastapi import APIRouter

from services.report_service import (
    get_dashboard_statistics,
    get_revenue_by_day
)


router = APIRouter(
    prefix="/dashboard",
    tags=["Dashboard"]
)


@router.get("/statistics")
def get_statistics():

    statistics = get_dashboard_statistics()

    statistics["today_total_revenue"] = (
        statistics["today_sales_revenue"]
        + statistics["today_sessions_revenue"]
    )

    return {
        "success": True,
        "data": statistics
    }


@router.get("/revenue")
def get_revenue(
    start_date: date | None = None,
    end_date: date | None = None
):

    if end_date is None:
        end_date = date.today()

    if start_date is None:
        start_date = end_date - timedelta(days=6)

    revenue = get_revenue_by_day(
        start_date,
        end_date
    )

    return {
        "success": True,
        "data": revenue
    }
