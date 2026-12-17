
from services.catalog_service import (
    get_categories,
    get_games,
    get_game_by_id,
    validate_game_data
)


def main():
    print("=" * 50)
    print("BoardSpace — проверка модуля каталога")
    print("=" * 50)

    categories = get_categories()
    print(f"\nКоличество категорий: {len(categories)}")

    games = get_games()
    print(f"Количество активных игр: {len(games)}")

    print("\nПоиск по названию 'карк':")

    for game in get_games(search="карк"):
        print(game["title"], game["price"])

    print("\nИгры стоимостью от 2000 до 4000 рублей:")

    for game in get_games(
        min_price=2000,
        max_price=4000
    ):
        print(game["title"], game["price"])

    if games:
        game = get_game_by_id(games[0]["id"])

        print("\nКарточка товара:")
        print(f"Название: {game['title']}")
        print(f"Категория: {game['category_name']}")
        print(f"Цена: {game['price']}")
        print(f"Остаток: {game['stock']}")

        invalid_data = dict(game)
        invalid_data["stock"] = -5

        print("\nПроверка отрицательного остатка:")

        try:
            validate_game_data(invalid_data)
        except ValueError as error:
            print(f"Ошибка корректно обработана: {error}")
        else:
            raise AssertionError(
                "Проверка отрицательного остатка не пройдена"
            )

    print("\nПроверка завершена!")


if __name__ == "__main__":
    main()
