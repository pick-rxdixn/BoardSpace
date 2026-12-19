
from decimal import Decimal
from typing import Literal

from fastapi import (
    APIRouter,
    HTTPException,
    Query
)

from fastapi.encoders import jsonable_encoder

from pydantic import AwareDatetime

from api.schemas.bookings import (
    BookingCalculation,
    BookingCreate,
    BookingUpdate
)

from api.routers.tables import require_table

from services.booking_service import (
    get_bookings,
    get_booking_by_id,
    calculate_booking_cost,
    add_booking,
    update_booking,
    cancel_booking,
    get_booking_statistics
)


router = APIRouter(
    prefix="/bookings",
    tags=["Bookings"]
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


def require_booking(booking_id):

    booking = get_booking_by_id(
        booking_id
    )

    if booking is None:
        raise HTTPException(
            status_code=404,
            detail="Бронирование не найдено"
        )

    return booking


@router.get("")
def list_bookings(
    search: str = "",
    status: Literal[
        "confirmed",
        "completed",
        "cancelled"
    ] | None = None,
    start_at: AwareDatetime | None = None,
    end_at: AwareDatetime | None = None,
    table_id: int | None = Query(
        default=None,
        gt=0
    )
):

    if (
        start_at is not None
        and end_at is not None
        and end_at <= start_at
    ):
        raise ValueError(
            "Некорректный период"
        )

    bookings = get_bookings(
        search=search,
        status=status,
        start_at=start_at,
        end_at=end_at,
        table_id=table_id
    )

    return success(bookings)


@router.get("/statistics")
def booking_statistics():

    return success(
        get_booking_statistics()
    )


@router.post("/calculate")
def calculate_booking(
    payload: BookingCalculation
):

    table = require_table(
        payload.table_id
    )

    if not table["is_active"]:
        raise ValueError(
            "Игровой стол недоступен"
        )

    if payload.guest_count > table["capacity"]:
        raise ValueError(
            "Превышена вместимость стола"
        )

    cost = calculate_booking_cost(
        payload.start_at,
        payload.end_at,
        table["hourly_rate"]
    )

    return success({
        "table_id": table["id"],
        "table_number": table["table_number"],
        "hourly_rate": table["hourly_rate"],
        "start_at": payload.start_at,
        "end_at": payload.end_at,
        "guest_count": payload.guest_count,
        "estimated_cost": cost
    })


@router.get("/{booking_id}")
def retrieve_booking(booking_id: int):

    return success(
        require_booking(booking_id)
    )


@router.post("", status_code=201)
def create_booking(payload: BookingCreate):

    result = add_booking(
        payload.model_dump()
    )

    return success(
        require_booking(result["id"])
    )


@router.put("/{booking_id}")
def edit_booking(
    booking_id: int,
    payload: BookingUpdate
):

    require_booking(booking_id)

    update_booking(
        booking_id,
        payload.model_dump()
    )

    return success(
        require_booking(booking_id)
    )


@router.patch("/{booking_id}/cancel")
def remove_booking(booking_id: int):

    require_booking(booking_id)

    cancel_booking(booking_id)

    return success(
        require_booking(booking_id)
    )
