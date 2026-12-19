
from pydantic import BaseModel, Field, ConfigDict


class CustomerCreate(BaseModel):

    model_config = ConfigDict(
        str_strip_whitespace=True,
        extra="forbid"
    )

    full_name: str = Field(
        min_length=1,
        max_length=150
    )

    phone: str = Field(
        min_length=1,
        max_length=30
    )

    email: str | None = Field(
        default=None,
        max_length=254
    )


class CustomerUpdate(CustomerCreate):
    pass
