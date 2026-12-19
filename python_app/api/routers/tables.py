
from datetime import datetime, timezone
from decimal import Decimal

from fastapi import (
    APIRouter,
    HTTPException,
    Query
)

from fastapi.encoders import jsonable_encoder

from pydantic import AwareDatetime

from db import fetch_all, fetch_one


router = APIRouter(
    prefix="/tables",
    tags=["Game Tables"]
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


def require_table(table_id):

    table = fetch_one("""
        SELECT *
        FROM v_table_status
        WHERE id = %s
    """, (table_id,))

    if table is None:
        raise HTTPException(
            status_code=404,
            detail="Игровой стол не найден"
        )

    return table


@router.get("")
def list_tables(
    active_only: bool = True,
    min_capacity: int | None = Query(
        default=None,
        gt=0
    )
):

    query = """
        SELECT *
        FROM v_table_status
        WHERE 1 = 1
    """

    params = []

    if active_only:
        query += " AND is_active = TRUE"

    if min_capacity is not None:

        query += " AND capacity >= %s"
        params.append(min_capacity)

    query += " ORDER BY table_number"

    return success(
        fetch_all(query, params)
    )


@router.get("/{table_id}")
def retrieve_table(table_id: int):

    return success(
        require_table(table_id)
    )


@router.get("/{table_id}/availability")
def check_availability(
    table_id: int,
    start_at: AwareDatetime,
    end_at: AwareDatetime,
    guest_count: int = Query(gt=0),
    exclude_booking_id: int | None = Query(
        default=None,
        gt=0
    )
):

    table = require_table(table_id)

    if end_at <= start_at:
        raise ValueError(
            "Некорректный период бронирования"
        )

    reasons = []

    if start_at <= datetime.now(timezone.utc):
        reasons.append(
            "Время начала должно быть в будущем"
        )

    if not table["is_active"]:
        reasons.append(
            "Игровой стол недоступен"
        )

    if guest_count > table["capacity"]:
        reasons.append(
            "Превышена вместимость стола"
        )

    query = """
        SELECT
            id,
            start_at,
            end_at
        FROM bookings
        WHERE table_id = %s
            AND status = 'confirmed'
            AND start_at < %s
            AND end_at > %s
    """

    params = [
        table_id,
        end_at,
        start_at
    ]

    if exclude_booking_id is not None:

        query += " AND id <> %s"
        params.append(exclude_booking_id)

    conflicts = fetch_all(
        query,
        params
    )

    if conflicts:
        reasons.append(
            "Стол уже забронирован "
            "на выбранное время"
        )

    active_session = fetch_one("""
        SELECT id, start_at
        FROM sessions
        WHERE table_id = %s
            AND status = 'active'
            AND start_at < %s
    """, (
        table_id,
        end_at
    ))

    if active_session is not None:
        reasons.append(
            "На столе имеется активная сессия"
        )

    return success({
        "table_id": table_id,
        "table_number": table["table_number"],
        "available": len(reasons) == 0,
        "capacity": table["capacity"],
        "guest_count": guest_count,
        "hourly_rate": table["hourly_rate"],
        "start_at": start_at,
        "end_at": end_at,
        "reasons": reasons,
        "conflicts": conflicts
    })
