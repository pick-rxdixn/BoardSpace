
from decimal import Decimal

from pydantic import BaseModel, Field, ConfigDict


class GameCreate(BaseModel):

    model_config = ConfigDict(
        str_strip_whitespace=True,
        extra="forbid"
    )

    title: str = Field(
        min_length=1,
        max_length=200
    )

    category_id: int = Field(gt=0)

    publisher: str | None = Field(
        default=None,
        max_length=150
    )

    description: str | None = None

    min_players: int = Field(gt=0)
    max_players: int = Field(gt=0)

    min_age: int = Field(ge=0)
    duration_minutes: int = Field(gt=0)

    price: Decimal = Field(
        ge=0,
        max_digits=10,
        decimal_places=2
    )

    stock: int = Field(
        default=0,
        ge=0,
        le=2147483647
    )


class GameUpdate(GameCreate):
    pass


class StockChange(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    quantity_change: int = Field(
        ge=-2147483647,
        le=2147483647
    )
