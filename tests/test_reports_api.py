
from datetime import date, timedelta

import pytest

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)

PREFIX = "/api/v1/reports"


def get_period():

    end = date.today()
    start = end - timedelta(days=29)

    return {
        "start_date": start.isoformat(),
        "end_date": end.isoformat()
    }


@pytest.mark.parametrize(
    "endpoint",
    [
        "revenue",
        "summary",
        "top-games",
        "categories",
        "payments",
        "attendance",
        "tables",
        "bookings",
        "customers",
        "stock",
        "stock-summary"
    ]
)
def test_report_endpoint(endpoint):

    response = client.get(
        f"{PREFIX}/{endpoint}"
    )

    assert response.status_code == 200, response.text

    result = response.json()

    assert result["success"] is True

    assert isinstance(
        result["data"],
        (list, dict)
    )


def test_report_period():

    response = client.get(
        f"{PREFIX}/revenue",
        params=get_period()
    )

    assert response.status_code == 200


def test_invalid_period():

    response = client.get(
        f"{PREFIX}/revenue",
        params={
            "start_date": "2026-12-19",
            "end_date": "2026-12-01"
        }
    )

    assert response.status_code == 400


def test_invalid_date():

    response = client.get(
        f"{PREFIX}/revenue",
        params={
            "start_date": "invalid-date"
        }
    )

    assert response.status_code == 422


def test_top_games_limit():

    response = client.get(
        f"{PREFIX}/top-games",
        params={
            **get_period(),
            "limit": 3
        }
    )

    assert response.status_code == 200

    assert len(
        response.json()["data"]
    ) <= 3


def test_invalid_top_games_limit():

    response = client.get(
        f"{PREFIX}/top-games",
        params={"limit": 0}
    )

    assert response.status_code == 422


def test_csv_export():

    response = client.get(
        f"{PREFIX}/export/stock"
    )

    assert response.status_code == 200

    assert "text/csv" in (
        response.headers["content-type"]
    )

    assert "attachment" in (
        response.headers["content-disposition"]
    )

    assert response.content.startswith(
        b"\xef\xbb\xbf"
    )

    assert len(response.content) > 3


def test_invalid_report_type():

    response = client.get(
        f"{PREFIX}/export/unknown"
    )

    assert response.status_code == 422
