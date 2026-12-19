
from decimal import Decimal
from typing import Literal

from pydantic import (
    BaseModel,
    Field,
    ConfigDict,
    model_validator
)


class SaleItem(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    game_id: int = Field(
        gt=0,
        le=2147483647
    )

    quantity: int = Field(
        gt=0,
        le=2147483647
    )

    unit_price: Decimal = Field(
        ge=0,
        max_digits=10,
        decimal_places=2
    )


class CartPreview(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    items: list[SaleItem] = Field(
        min_length=1
    )

    @model_validator(mode="after")
    def validate_items(self):

        game_ids = [
            item.game_id
            for item in self.items
        ]

        if len(game_ids) != len(set(game_ids)):
            raise ValueError(
                "Корзина содержит повторяющиеся игры"
            )

        return self


class SaleCreate(CartPreview):

    payment_method: Literal[
        "cash",
        "card",
        "sbp"
    ]

    customer_id: int | None = Field(
        default=None,
        gt=0,
        le=2147483647
    )

    notes: str | None = None
