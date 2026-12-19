
from decimal import Decimal
from typing import Literal

from fastapi import (
    APIRouter,
    HTTPException,
    Query
)

from fastapi.encoders import jsonable_encoder

from pydantic import AwareDatetime

from api.schemas.sales import (
    CartPreview,
    SaleCreate
)

from services.sale_service import (
    PAYMENT_METHODS,
    get_sales,
    get_sale_by_id,
    get_sale_items,
    get_sellable_games,
    create_cart,
    add_to_cart,
    calculate_cart_total,
    get_cart_items,
    get_cart_quantity,
    create_sale,
    get_sales_statistics,
    get_payment_statistics,
    get_top_selling_games
)


router = APIRouter(
    prefix="/sales",
    tags=["Sales"]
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


def require_sale(sale_id):

    sale = get_sale_by_id(sale_id)

    if sale is None:
        raise HTTPException(
            status_code=404,
            detail="Продажа не найдена"
        )

    return sale


def build_cart(items):

    cart = create_cart()

    for item in items:

        add_to_cart(
            cart,
            item.game_id,
            item.quantity
        )

        actual_price = cart[
            item.game_id
        ]["unit_price"]

        if actual_price != item.unit_price:

            title = cart[
                item.game_id
            ]["title"]

            raise ValueError(
                f"Цена игры «{title}» изменилась. "
                "Обновите корзину."
            )

    return cart


@router.get("")
def list_sales(
    search: str = "",
    payment_method: Literal[
        "cash",
        "card",
        "sbp"
    ] | None = None,
    start_at: AwareDatetime | None = None,
    end_at: AwareDatetime | None = None,
    customer_id: int | None = Query(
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

    sales = get_sales(
        search=search,
        payment_method=payment_method,
        start_at=start_at,
        end_at=end_at,
        customer_id=customer_id
    )

    return success(sales)


@router.get("/statistics")
def sales_statistics():

    return success(
        get_sales_statistics()
    )


@router.get("/payment-statistics")
def payment_statistics():

    statistics = get_payment_statistics()

    return success(statistics)


@router.get("/top-games")
def top_games(
    limit: int = Query(
        default=10,
        ge=1,
        le=100
    )
):

    return success(
        get_top_selling_games(limit)
    )


@router.get("/products")
def sellable_games(
    search: str = "",
    category_id: int | None = Query(
        default=None,
        gt=0
    )
):

    return success(
        get_sellable_games(
            search=search,
            category_id=category_id
        )
    )


@router.post("/preview")
def preview_sale(payload: CartPreview):

    cart = build_cart(
        payload.items
    )

    return success({
        "items": get_cart_items(cart),
        "items_count": len(cart),
        "total_quantity": get_cart_quantity(cart),
        "total_amount": calculate_cart_total(cart)
    })


@router.post("/checkout", status_code=201)
def checkout(payload: SaleCreate):

    cart = build_cart(
        payload.items
    )

    result = create_sale(
        cart=cart,
        payment_method=payload.payment_method,
        customer_id=payload.customer_id,
        notes=payload.notes
    )

    return success(result)


@router.get("/{sale_id}")
def retrieve_sale(sale_id: int):

    return success(
        require_sale(sale_id)
    )


@router.get("/{sale_id}/items")
def sale_items(sale_id: int):

    require_sale(sale_id)

    return success(
        get_sale_items(sale_id)
    )


@router.get("/{sale_id}/receipt")
def sale_receipt(sale_id: int):

    sale = require_sale(sale_id)

    items = get_sale_items(sale_id)

    return success({
        "store_name": "BoardSpace",
        "receipt_number": sale["id"],
        "sold_at": sale["sold_at"],
        "customer_name": sale["customer_name"],
        "payment_method": sale["payment_method"],
        "payment_method_name": PAYMENT_METHODS.get(
            sale["payment_method"],
            sale["payment_method"]
        ),
        "items": items,
        "items_count": sale["items_count"],
        "total_quantity": sale["total_quantity"],
        "total_amount": sale["total_amount"],
        "notes": sale["notes"]
    })
