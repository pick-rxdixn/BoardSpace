
from fastapi import (
    APIRouter,
    HTTPException,
    Query
)

from api.schemas.play_library import (
    PlayGameCreate,
    QuantityChange,
    QuantityDecrease,
    PlayGameNotes
)

from services.play_game_service import (
    get_play_games,
    get_play_game_by_id,
    get_games_not_in_library,
    add_play_game,
    increase_quantity,
    decrease_quantity,
    mark_unavailable,
    restore_availability,
    update_play_game_notes,
    activate_play_game,
    deactivate_play_game,
    get_play_library_statistics
)


router = APIRouter(
    prefix="/play-library",
    tags=["Play Library"]
)


def success(data):

    return {
        "success": True,
        "data": data
    }


def require_play_game(play_game_id):

    game = get_play_game_by_id(
        play_game_id
    )

    if game is None:
        raise HTTPException(
            status_code=404,
            detail="Игра в игротеке не найдена"
        )

    return game


@router.get("")
def list_play_games(
    search: str = "",
    category_id: int | None = Query(
        default=None,
        gt=0
    ),
    available_only: bool = False,
    active_only: bool = True
):

    games = get_play_games(
        search=search,
        category_id=category_id,
        available_only=available_only,
        active_only=active_only
    )

    return success(games)


@router.get("/statistics")
def library_statistics():

    return success(
        get_play_library_statistics()
    )


@router.get("/available-games")
def available_catalog_games():

    return success(
        get_games_not_in_library()
    )


@router.get("/{play_game_id}")
def retrieve_play_game(play_game_id: int):

    return success(
        require_play_game(play_game_id)
    )


@router.post("", status_code=201)
def create_play_game(
    payload: PlayGameCreate
):

    play_game_id = add_play_game(
        payload.model_dump()
    )

    return success(
        require_play_game(play_game_id)
    )


@router.patch("/{play_game_id}/increase")
def increase_play_game_quantity(
    play_game_id: int,
    payload: QuantityChange
):

    require_play_game(play_game_id)

    result = increase_quantity(
        play_game_id,
        payload.amount
    )

    return success(result)


@router.patch("/{play_game_id}/decrease")
def decrease_play_game_quantity(
    play_game_id: int,
    payload: QuantityDecrease
):

    require_play_game(play_game_id)

    result = decrease_quantity(
        play_game_id,
        payload.amount,
        from_unavailable=payload.from_unavailable
    )

    return success(result)


@router.patch("/{play_game_id}/unavailable")
def make_play_game_unavailable(
    play_game_id: int,
    payload: QuantityChange
):
    require_play_game(play_game_id)

    result = mark_unavailable(
        play_game_id,
        payload.amount
    )

    return success(result)


@router.patch("/{play_game_id}/restore")
def restore_play_game(
    play_game_id: int,
    payload: QuantityChange
):

    require_play_game(play_game_id)

    result = restore_availability(
        play_game_id,
        payload.amount
    )

    return success(result)


@router.patch("/{play_game_id}/notes")
def edit_play_game_notes(
    play_game_id: int,
    payload: PlayGameNotes
):

    require_play_game(play_game_id)

    update_play_game_notes(
        play_game_id,
        payload.notes
    )

    return success(
        require_play_game(play_game_id)
    )


@router.patch("/{play_game_id}/activate")
def enable_play_game(play_game_id: int):

    require_play_game(play_game_id)

    activate_play_game(play_game_id)

    return success(
        require_play_game(play_game_id)
    )


@router.patch("/{play_game_id}/deactivate")
def disable_play_game(play_game_id: int):

    require_play_game(play_game_id)

    deactivate_play_game(play_game_id)

    return success(
        require_play_game(play_game_id)
    )
