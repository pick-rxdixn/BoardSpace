
from datetime import (
    datetime,
    timedelta,
    timezone
)

from decimal import Decimal

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)

PREFIX = "/api/v1"


def get_period():

    start = (
        datetime.now(timezone.utc)
        + timedelta(days=30)
    )

    end = start + timedelta(
        hours=2,
        minutes=30
    )

    return {
        "start_at": start.isoformat(),
        "end_at": end.isoformat()
    }


def test_tables():

    response = client.get(
        f"{PREFIX}/tables"
    )

    assert response.status_code == 200

    tables = response.json()["data"]

    assert len(tables) > 0

    for table in tables:
        assert table["capacity"] > 0
        assert Decimal(table["hourly_rate"]) > 0

        assert table["status"] in (
            "available",
            "occupied",
            "reserved",
            "unavailable"
        )


def test_table_capacity_filter():

    response = client.get(
        f"{PREFIX}/tables",
        params={"min_capacity": 6}
    )

    assert response.status_code == 200

    for table in response.json()["data"]:
        assert table["capacity"] >= 6


def test_table_details():

    response = client.get(
        f"{PREFIX}/tables/3"
    )

    assert response.status_code == 200
    assert response.json()["data"]["id"] == 3


def test_table_not_found():

    response = client.get(
        f"{PREFIX}/tables/2147483647"
    )

    assert response.status_code == 404


def test_table_availability():

    response = client.get(
        f"{PREFIX}/tables/3/availability",
        params={
            **get_period(),
            "guest_count": 4
        }
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert isinstance(
        data["available"],
        bool
    )

    assert isinstance(
        data["reasons"],
        list
    )


def test_table_capacity_exceeded():

    response = client.get(
        f"{PREFIX}/tables/3/availability",
        params={
            **get_period(),
            "guest_count": 100
        }
    )

    assert response.status_code == 200

    assert (
        response.json()["data"]["available"]
        is False
    )


def test_bookings():

    response = client.get(
        f"{PREFIX}/bookings"
    )

    assert response.status_code == 200

    assert isinstance(
        response.json()["data"],
        list
    )


def test_booking_status_filter():

    response = client.get(
        f"{PREFIX}/bookings",
        params={"status": "confirmed"}
    )

    assert response.status_code == 200

    for booking in response.json()["data"]:
        assert booking["status"] == "confirmed"


def test_booking_statistics():

    response = client.get(
        f"{PREFIX}/bookings/statistics"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data["total_bookings"] == (
        data["confirmed_bookings"]
        + data["completed_bookings"]
        + data["cancelled_bookings"]
    )


def test_booking_calculation():

    response = client.post(
        f"{PREFIX}/bookings/calculate",
        json={
            **get_period(),
            "table_id": 3,
            "guest_count": 4
        }
    )

    assert response.status_code == 200

    data = response.json()["data"]

    expected = (
        Decimal(data["hourly_rate"])
        * Decimal("2.5")
    )

    assert (
        Decimal(data["estimated_cost"])
        == expected
    )


def test_calculation_capacity_error():

    response = client.post(
        f"{PREFIX}/bookings/calculate",
        json={
            **get_period(),
            "table_id": 3,
            "guest_count": 100
        }
    )

    assert response.status_code == 400


def test_invalid_booking_period():

    period = get_period()

    response = client.post(
        f"{PREFIX}/bookings/calculate",
        json={
            "table_id": 3,
            "guest_count": 4,
            "start_at": period["end_at"],
            "end_at": period["start_at"]
        }
    )

    assert response.status_code == 422


def test_booking_without_timezone():

    response = client.post(
        f"{PREFIX}/bookings/calculate",
        json={
            "table_id": 3,
            "guest_count": 4,
            "start_at": "2027-01-20T14:00:00",
            "end_at": "2027-01-20T16:00:00"
        }
    )

    assert response.status_code == 422


def test_booking_not_found():

    response = client.get(
        f"{PREFIX}/bookings/2147483647"
    )

    assert response.status_code == 404


def test_invalid_booking_status():

    response = client.get(
        f"{PREFIX}/bookings",
        params={"status": "unknown"}
    )

    assert response.status_code == 422
