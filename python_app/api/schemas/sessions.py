
from pydantic import BaseModel, Field, ConfigDict


class SessionStart(BaseModel):

    model_config = ConfigDict(
        extra="forbid"
    )

    table_id: int = Field(
        gt=0,
        le=2147483647
    )

    guest_count: int = Field(
        gt=0,
        le=2147483647
    )

    customer_id: int | None = Field(
        default=None,
        gt=0,
        le=2147483647
    )
