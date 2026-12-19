
from decimal import Decimal

from fastapi.testclient import TestClient

from api.app import app


client = TestClient(app)

PREFIX = "/api/v1"


def get_test_product():

    response = client.get(
        f"{PREFIX}/sales/products"
    )

    assert response.status_code == 200

    products = response.json()["data"]

    assert len(products) > 0

    return products[0]


def get_test_item():

    product = get_test_product()

    return {
        "game_id": product["id"],
        "quantity": 1,
        "unit_price": str(product["price"])
    }


def test_sales():

    response = client.get(
        f"{PREFIX}/sales"
    )

    assert response.status_code == 200

    for sale in response.json()["data"]:

        assert Decimal(
            sale["total_amount"]
        ) >= 0

        assert sale["total_quantity"] >= 0


def test_sales_statistics():

    response = client.get(
        f"{PREFIX}/sales/statistics"
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data["sales_count"] >= 0

    assert Decimal(
        data["total_revenue"]
    ) >= 0


def test_payment_statistics():

    response = client.get(
        f"{PREFIX}/sales/payment-statistics"
    )

    assert response.status_code == 200

    for item in response.json()["data"]:

        assert item["payment_method"] in (
            "cash",
            "card",
            "sbp"
        )


def test_top_games():

    response = client.get(
        f"{PREFIX}/sales/top-games",
        params={"limit": 5}
    )

    assert response.status_code == 200

    assert len(
        response.json()["data"]
    ) <= 5


def test_sellable_products():

    response = client.get(
        f"{PREFIX}/sales/products"
    )

    assert response.status_code == 200

    for product in response.json()["data"]:
        assert product["stock"] > 0


def test_sale_details():

    sale_id = get_test_sale_id()

    response = client.get(
        f"{PREFIX}/sales/{sale_id}"
    )

    assert response.status_code == 200

    assert response.json()["data"]["id"] == sale_id


def test_sale_items():

    sale_id = get_test_sale_id()

    response = client.get(
        f"{PREFIX}/sales/{sale_id}/items"
    )

    assert response.status_code == 200

    items = response.json()["data"]

    assert len(items) > 0

    for item in items:

        expected = (
            Decimal(item["unit_price"])
            * item["quantity"]
        )

        assert Decimal(
            item["subtotal"]
        ) == expected

def get_test_sale_id():

    response = client.get(
        f"{PREFIX}/sales"
    )

    assert response.status_code == 200

    sales = response.json()["data"]

    assert len(sales) > 0, (
        "В базе данных отсутствуют продажи"
    )

    return sales[0]["id"]

def test_sale_receipt():

    sale_id = get_test_sale_id()

    response = client.get(
        f"{PREFIX}/sales/{sale_id}/receipt"
    )

    assert response.status_code == 200

    receipt = response.json()["data"]

    total = sum(
        (
            Decimal(item["subtotal"])
            for item in receipt["items"]
        ),
        Decimal("0.00")
    )

    assert receipt["store_name"] == "BoardSpace"

    assert receipt["receipt_number"] == sale_id

    assert Decimal(
        receipt["total_amount"]
    ) == total


def test_sale_not_found():

    response = client.get(
        f"{PREFIX}/sales/2147483647"
    )

    assert response.status_code == 404


def test_cart_preview():

    item = get_test_item()

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={"items": [item]}
    )

    assert response.status_code == 200

    data = response.json()["data"]

    assert data["total_quantity"] == 1

    assert Decimal(
        data["total_amount"]
    ) == Decimal(item["unit_price"])


def test_empty_cart():

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={"items": []}
    )

    assert response.status_code == 422


def test_insufficient_stock():

    product = get_test_product()

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={
            "items": [
                {
                    "game_id": product["id"],
                    "quantity": product["stock"] + 1,
                    "unit_price": str(product["price"])
                }
            ]
        }
    )

    assert response.status_code == 400


def test_changed_price():

    item = get_test_item()

    item["unit_price"] = (
        "0.01"
        if Decimal(item["unit_price"]) == 0
        else "0.00"
    )

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={"items": [item]}
    )

    assert response.status_code == 400


def test_duplicate_cart_items():

    item = get_test_item()

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={
            "items": [item, item]
        }
    )

    assert response.status_code == 422


def test_invalid_payment_method():

    response = client.post(
        f"{PREFIX}/sales/checkout",
        json={
            "items": [get_test_item()],
            "payment_method": "unknown"
        }
    )

    assert response.status_code == 422


def test_invalid_quantity():

    item = get_test_item()

    item["quantity"] = -1

    response = client.post(
        f"{PREFIX}/sales/preview",
        json={"items": [item]}
    )

    assert response.status_code == 422
