
from decimal import Decimal
from typing import Literal

from fastapi import (
    APIRouter,
    HTTPException,
    Query
)

from fastapi.encoders import jsonable_encoder

from pydantic import AwareDatetime

from api.schemas.sessions import SessionStart

from api.routers.tables import require_table
from api.routers.bookings import require_booking

from services.session_service import (
    get_sessions,
    get_session_by_id,
    get_active_sessions,
    get_current_session_cost,
    start_session,
    start_session_from_booking,
    get_next_booking,
    finish_session,
    get_session_statistics
)


router = APIRouter(
    prefix="/sessions",
    tags=["Sessions"]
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


def require_session(session_id):

    session = get_session_by_id(
        session_id
    )

    if session is None:
        raise HTTPException(
            status_code=404,
            detail="Игровая сессия не найдена"
        )

    return session


@router.get("")
def list_sessions(
    search: str = "",
    status: Literal[
        "active",
        "completed"
    ] | None = None,
    table_id: int | None = Query(
        default=None,
        gt=0
    ),
    start_at: AwareDatetime | None = None,
    end_at: AwareDatetime | None = None
):

    if (
        start_at is not None
        and end_at is not None
        and end_at <= start_at
    ):
        raise ValueError(
            "Некорректный период"
        )

    sessions = get_sessions(
        search=search,
        status=status,
        table_id=table_id,
        start_at=start_at,
        end_at=end_at
    )

    return success(sessions)


@router.get("/active")
def list_active_sessions():

    return success(
        get_active_sessions()
    )


@router.get("/statistics")
def session_statistics():

    return success(
        get_session_statistics()
    )


@router.get("/next-booking/{table_id}")
def next_booking(table_id: int):
    require_table(table_id)

    return success(
        get_next_booking(table_id)
    )


@router.get("/{session_id}")
def retrieve_session(session_id: int):

    return success(
        require_session(session_id)
    )


@router.get("/{session_id}/cost")
def current_session_cost(session_id: int):

    session = require_session(session_id)

    cost = get_current_session_cost(
        session_id
    )

    return success({
        "session_id": session_id,
        "status": session["status"],
        "hourly_rate": session["hourly_rate"],
        "current_cost": cost
    })


@router.post("/start", status_code=201)
def create_session(payload: SessionStart):

    session_id = start_session(
        table_id=payload.table_id,
        guest_count=payload.guest_count,
        customer_id=payload.customer_id
    )

    return success(
        require_session(session_id)
    )


@router.post(
    "/from-booking/{booking_id}",
    status_code=201
)
def create_session_from_booking(
    booking_id: int
):

    require_booking(booking_id)

    session_id = start_session_from_booking(
        booking_id
    )

    return success(
        require_session(session_id)
    )


@router.patch("/{session_id}/finish")
def complete_session(session_id: int):

    require_session(session_id)

    result = finish_session(
        session_id
    )

    return success(result)
