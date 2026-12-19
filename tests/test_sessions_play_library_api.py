
from decimal import Decimal

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)

PREFIX = "/api/v1"


def test_sessions():

    response = client.get(
        f"{PREFIX}/sessions"
    )

    assert response.status_code == 200

    for session in response.json()["data"]:

        assert session["status"] in (
            "active",
            "completed"
        )

        assert session["guest_count"] > 0

        assert Decimal(
            session["hourly_rate"]
        ) > 0


def test_active_sessions():

    response = client.get(
        f"{PREFIX}/sessions/active"
    )

    assert response.status_code == 200

    for session in response.json()["data"]:
        assert session["status"] == "active"


def test_session_statistics():

    response = client.get(
        f"{PREFIX}/sessions/statistics"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data["total_sessions"] == (
        data["active_sessions"]
        + data["completed_sessions"]
    )


def test_completed_session_filter():

    response = client.get(
        f"{PREFIX}/sessions",
        params={"status": "completed"}
    )

    assert response.status_code == 200

    for session in response.json()["data"]:
        assert session["status"] == "completed"


def test_session_details():

    response = client.get(
        f"{PREFIX}/sessions/1"
    )

    assert response.status_code == 200
    assert response.json()["data"]["id"] == 1


def test_session_cost():

    response = client.get(
        f"{PREFIX}/sessions/1/cost"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert Decimal(
        data["current_cost"]
    ) >= 0


def test_session_not_found():

    response = client.get(
        f"{PREFIX}/sessions/2147483647"
    )

    assert response.status_code == 404


def test_invalid_session_status():

    response = client.get(
        f"{PREFIX}/sessions",
        params={"status": "unknown"}
    )

    assert response.status_code == 422


def test_invalid_session_start():

    response = client.post(
        f"{PREFIX}/sessions/start",
        json={
            "table_id": 1,
            "guest_count": 0
        }
    )

    assert response.status_code == 422


def test_next_booking():

    response = client.get(
        f"{PREFIX}/sessions/next-booking/3"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data is None or isinstance(
        data,
        dict
    )


def test_play_library():

    response = client.get(
        f"{PREFIX}/play-library"
    )

    assert response.status_code == 200

    for game in response.json()["data"]:

        assert game["quantity"] >= 0

        assert (
            0 <= game["unavailable_quantity"]
            <= game["quantity"]
        )

        assert game["available_quantity"] == (
            game["quantity"]
            - game["unavailable_quantity"]
        )


def test_play_library_search():

    response = client.get(
        f"{PREFIX}/play-library",
        params={"search": "карк"}
    )

    assert response.status_code == 200

    games = response.json()["data"]

    assert len(games) > 0

    for game in games:
        assert "карк" in game["title"].lower()


def test_available_play_games():

    response = client.get(
        f"{PREFIX}/play-library",
        params={"available_only": True}
    )

    assert response.status_code == 200

    for game in response.json()["data"]:
        assert game["available_quantity"] > 0


def test_play_library_statistics():

    response = client.get(
        f"{PREFIX}/play-library/statistics"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data["total_quantity"] == (
        data["available_quantity"]
        + data["unavailable_quantity"]
    )


def test_games_not_in_library():

    response = client.get(
        f"{PREFIX}/play-library/available-games"
    )

    assert response.status_code == 200

    assert isinstance(
        response.json()["data"],
        list
    )


def test_play_game_not_found():

    response = client.get(
        f"{PREFIX}/play-library/2147483647"
    )

    assert response.status_code == 404


def test_invalid_play_game_quantity():

    response = client.post(
        f"{PREFIX}/play-library",
        json={
            "game_id": 1,
            "quantity": 2,
            "unavailable_quantity": 5
        }
    )

    assert response.status_code == 422


def test_invalid_quantity_change():

    response = client.patch(
        f"{PREFIX}/play-library/1/increase",
        json={
            "amount": -1
        }
    )

    assert response.status_code == 422
