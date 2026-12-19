
from decimal import Decimal

from fastapi import APIRouter, HTTPException, Query
from fastapi.encoders import jsonable_encoder

from api.schemas.catalog import (
    GameCreate,
    GameUpdate,
    StockChange
)

from services.catalog_service import (
    get_categories,
    get_games,
    get_game_by_id,
    add_game,
    update_game,
    change_stock,
    activate_game,
    deactivate_game
)


router = APIRouter(
    tags=["Catalog"]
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


def require_game(game_id):

    game = get_game_by_id(game_id)

    if game is None:
        raise HTTPException(
            status_code=404,
            detail="Игра не найдена"
        )

    return game


@router.get("/categories")
def list_categories():

    return success(get_categories())


@router.get("/games")
def list_games(
    search: str = "",
    category_id: int | None = Query(
        default=None,
        gt=0
    ),
    min_price: Decimal | None = Query(
        default=None,
        ge=0
    ),
    max_price: Decimal | None = Query(
        default=None,
        ge=0
    ),
    active_only: bool = True
):

    if (
        min_price is not None
        and max_price is not None
        and min_price > max_price
    ):
        raise ValueError(
            "Минимальная цена не может быть "
            "выше максимальной"
        )

    games = get_games(
        search=search,
        category_id=category_id,
        min_price=min_price,
        max_price=max_price,
        active_only=active_only
    )

    return success(games)


@router.get("/games/{game_id}")
def retrieve_game(game_id: int):

    return success(require_game(game_id))


@router.post("/games", status_code=201)
def create_game(payload: GameCreate):

    game_id = add_game(
        payload.model_dump()
    )

    return success(require_game(game_id))


@router.put("/games/{game_id}")
def edit_game(
    game_id: int,
    payload: GameUpdate
):

    require_game(game_id)

    update_game(
        game_id,
        payload.model_dump()
    )

    return success(require_game(game_id))


@router.patch("/games/{game_id}/stock")
def update_game_stock(
    game_id: int,
    payload: StockChange
):

    require_game(game_id)

    stock = change_stock(
        game_id,
        payload.quantity_change
    )

    return success({
        "game_id": game_id,
        "stock": stock
    })


@router.patch("/games/{game_id}/activate")
def enable_game(game_id: int):

    require_game(game_id)

    activate_game(game_id)

    return success(require_game(game_id))


@router.patch("/games/{game_id}/deactivate")
def disable_game(game_id: int):

    require_game(game_id)

    deactivate_game(game_id)

    return success(require_game(game_id))
