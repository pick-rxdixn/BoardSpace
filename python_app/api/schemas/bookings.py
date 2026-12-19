
from pydantic import (
    BaseModel,
    Field,
    ConfigDict,
    AwareDatetime,
    model_validator
)


class BookingPeriod(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    start_at: AwareDatetime
    end_at: AwareDatetime

    @model_validator(mode="after")
    def validate_period(self):

        if self.end_at <= self.start_at:
            raise ValueError(
                "Время окончания должно быть "
                "позже времени начала"
            )

        return self


class BookingCalculation(BookingPeriod):

    table_id: int = Field(gt=0)

    guest_count: int = Field(
        gt=0,
        le=2147483647
    )


class BookingCreate(BookingCalculation):

    customer_id: int = Field(gt=0)

    notes: str | None = None


class BookingUpdate(BookingCreate):
    pass
