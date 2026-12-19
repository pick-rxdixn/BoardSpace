
from pydantic import (
    BaseModel,
    Field,
    ConfigDict,
    model_validator
)


class PlayGameCreate(BaseModel):

    model_config = ConfigDict(
        extra="forbid",
        str_strip_whitespace=True
    )

    game_id: int = Field(
        gt=0,
        le=2147483647
    )

    quantity: int = Field(
        ge=0,
        le=2147483647
    )

    unavailable_quantity: int = Field(
        default=0,
        ge=0,
        le=2147483647
    )

    notes: str | None = None

    @model_validator(mode="after")
    def validate_quantity(self):

        if self.unavailable_quantity > self.quantity:
            raise ValueError(
                "Количество недоступных экземпляров "
                "не может превышать общее количество"
            )

        return self


class QuantityChange(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    amount: int = Field(
        gt=0,
        le=2147483647
    )


class QuantityDecrease(QuantityChange):

    from_unavailable: bool = False


class PlayGameNotes(BaseModel):

    model_config = ConfigDict(
        extra="forbid",
        str_strip_whitespace=True
    )

    notes: str | None = None
