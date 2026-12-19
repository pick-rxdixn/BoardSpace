
from datetime import date, timedelta

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)


def test_root():

    response = client.get("/")

    assert response.status_code == 200
    assert response.json()["application"] == "BoardSpace"


def test_system_info():

    response = client.get(
        "/api/v1/system/info"
    )

    assert response.status_code == 200

    data = response.json()

    assert data["name"] == "BoardSpace"
    assert data["database"] == "PostgreSQL"


def test_system_health():

    response = client.get(
        "/api/v1/system/health"
    )

    assert response.status_code == 200

    data = response.json()

    assert data["status"] == "ok"

    assert (
        data["database"]["status"]
        == "connected"
    )


def test_dashboard_statistics():

    response = client.get(
        "/api/v1/dashboard/statistics"
    )

    assert response.status_code == 200

    result = response.json()

    assert result["success"] is True

    data = result["data"]

    assert data["games_count"] >= 0
    assert data["customers_count"] >= 0
    assert data["tables_count"] >= 0


def test_dashboard_revenue():

    response = client.get(
        "/api/v1/dashboard/revenue"
    )

    assert response.status_code == 200

    result = response.json()

    assert result["success"] is True
    assert len(result["data"]) == 7


def test_invalid_period():

    today = date.today()

    response = client.get(
        "/api/v1/dashboard/revenue",
        params={
            "start_date": (
                today + timedelta(days=1)
            ).isoformat(),
            "end_date": today.isoformat()
        }
    )

    assert response.status_code == 400

    assert (
        response.json()["error"]["code"]
        == "BUSINESS_ERROR"
    )


def test_invalid_date():

    response = client.get(
        "/api/v1/dashboard/revenue",
        params={
            "start_date": "invalid-date"
        }
    )

    assert response.status_code == 422

    assert (
        response.json()["error"]["code"]
        == "VALIDATION_ERROR"
    )
