
from fastapi import APIRouter, HTTPException

from api.schemas.customers import (
    CustomerCreate,
    CustomerUpdate
)

from services.customer_service import (
    get_customers,
    get_customer_by_id,
    add_customer,
    update_customer,
    activate_customer,
    deactivate_customer
)


router = APIRouter(
    prefix="/customers",
    tags=["Customers"]
)


def success(data):

    return {
        "success": True,
        "data": data
    }


def require_customer(customer_id):

    customer = get_customer_by_id(
        customer_id
    )

    if customer is None:
        raise HTTPException(
            status_code=404,
            detail="Клиент не найден"
        )

    return customer


@router.get("")
def list_customers(
    search: str = "",
    active_only: bool = True
):

    customers = get_customers(
        search=search,
        active_only=active_only
    )

    return success(customers)


@router.get("/{customer_id}")
def retrieve_customer(customer_id: int):
    return success(
        require_customer(customer_id)
    )


@router.post("", status_code=201)
def create_customer(payload: CustomerCreate):

    customer_id = add_customer(
        payload.model_dump()
    )

    return success(
        require_customer(customer_id)
    )


@router.put("/{customer_id}")
def edit_customer(
    customer_id: int,
    payload: CustomerUpdate
):

    require_customer(customer_id)

    update_customer(
        customer_id,
        payload.model_dump()
    )

    return success(
        require_customer(customer_id)
    )


@router.patch("/{customer_id}/activate")
def enable_customer(customer_id: int):

    require_customer(customer_id)

    activate_customer(customer_id)

    return success(
        require_customer(customer_id)
    )


@router.patch("/{customer_id}/deactivate")
def disable_customer(customer_id: int):

    require_customer(customer_id)

    deactivate_customer(customer_id)

    return success(
        require_customer(customer_id)
    )
