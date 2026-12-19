
from decimal import Decimal

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)

PREFIX = "/api/v1"


def test_categories():

    response = client.get(
        f"{PREFIX}/categories"
    )

    assert response.status_code == 200
    assert response.json()["success"] is True
    assert isinstance(
        response.json()["data"],
        list
    )


def test_games():

    response = client.get(
        f"{PREFIX}/games"
    )

    assert response.status_code == 200

    games = response.json()["data"]

    for game in games:
        assert Decimal(game["price"]) >= 0
        assert game["stock"] >= 0
        assert game["is_active"] is True


def test_game_search():

    response = client.get(
        f"{PREFIX}/games",
        params={"search": "карк"}
    )

    assert response.status_code == 200

    for game in response.json()["data"]:
        assert "карк" in game["title"].lower()


def test_game_price_filter():

    response = client.get(
        f"{PREFIX}/games",
        params={"max_price": 3000}
    )

    assert response.status_code == 200

    for game in response.json()["data"]:
        assert Decimal(game["price"]) <= 3000


def test_invalid_price_range():

    response = client.get(
        f"{PREFIX}/games",
        params={
            "min_price": 5000,
            "max_price": 1000
        }
    )

    assert response.status_code == 400


def test_game_not_found():

    response = client.get(
        f"{PREFIX}/games/2147483647"
    )

    assert response.status_code == 404

    assert (
        response.json()["error"]["code"]
        == "NOT_FOUND"
    )


def test_invalid_game():

    response = client.post(
        f"{PREFIX}/games",
        json={
            "title": "",
            "category_id": 1,
            "min_players": 2,
            "max_players": 4,
            "min_age": 8,
            "duration_minutes": 30,
            "price": -100,
            "stock": 5
        }
    )

    assert response.status_code == 422


def test_customers():

    response = client.get(
        f"{PREFIX}/customers"
    )

    assert response.status_code == 200

    for customer in response.json()["data"]:
        assert customer["full_name"]
        assert customer["phone"]
        assert customer["is_active"] is True


def test_customer_search():

    response = client.get(
        f"{PREFIX}/customers",
        params={"search": "Иванов"}
    )

    assert response.status_code == 200

    for customer in response.json()["data"]:
        assert "иванов" in (
            customer["full_name"].lower()
        )


def test_customer_not_found():

    response = client.get(
        f"{PREFIX}/customers/2147483647"
    )

    assert response.status_code == 404


def test_invalid_customer():

    response = client.post(
        f"{PREFIX}/customers",
        json={
            "full_name": "",
            "phone": ""
        }
    )

    assert response.status_code == 422
