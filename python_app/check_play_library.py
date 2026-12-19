
from services.play_game_service import (
    get_play_games,
    get_play_game_by_id,
    get_games_not_in_library,
    validate_play_game_data,
    get_play_library_statistics
)


def main():
    print("=" * 60)
    print("BoardSpace — проверка игрового фонда")
    print("=" * 60)

    games = get_play_games()

    print(f"\nИгр в игротеке: {len(games)}")

    for game in games:
        print(
            f"{game['title']} | "
            f"Всего: {game['quantity']} | "
            f"Доступно: {game['available_quantity']} | "
            f"Недоступно: {game['unavailable_quantity']}"
        )

        assert game["quantity"] >= 0

        assert (
            0 <= game["unavailable_quantity"]
            <= game["quantity"]
        )

        assert game["available_quantity"] == (
            game["quantity"]
            - game["unavailable_quantity"]
        )

    print("\nПроверка поиска:")

    found = get_play_games(search="карк")

    for game in found:
        print(game["title"])

    print("\nПроверка фильтра доступности:")

    available = get_play_games(
        available_only=True
    )

    assert all(
        game["available_quantity"] > 0
        for game in available
    )

    print(f"Доступных наименований: {len(available)}")

    if games:
        game = get_play_game_by_id(
            games[0]["id"]
        )

        print("\nКарточка игры:")
        print(f"Название: {game['title']}")
        print(f"Категория: {game['category']}")
        print(f"Всего: {game['quantity']}")
        print(f"Примечание: {game['notes']}")

    print("\nИгры, отсутствующие в игротеке:")

    for game in get_games_not_in_library():
        print(game["title"])

    data = {
        "game_id": 1,
        "quantity": 3,
        "unavailable_quantity": 1,
        "notes": "Тестовая запись"
    }

    validate_play_game_data(data)

    print("\nКорректные данные: OK")

    invalid_cases = [
        {**data, "quantity": -1},
        {**data, "unavailable_quantity": -1},
        {**data, "unavailable_quantity": 4},
        {**data, "game_id": 0},
        {**data, "quantity": 2.5}
    ]

    print("\nПроверка некорректных данных:")

    for invalid_data in invalid_cases:
        try:
            validate_play_game_data(invalid_data)
        except ValueError as error:
            print(f"Ошибка корректно обработана: {error}")
        else:
            raise AssertionError(
                "Проверка не пройдена"
            )

    statistics = get_play_library_statistics()

    assert statistics["total_quantity"] == (
        statistics["available_quantity"]
        + statistics["unavailable_quantity"]
    )

    print("\nСтатистика игрового фонда:")

    print(f"Наименований: {statistics['games_count']}")
    print(f"Всего: {statistics['total_quantity']}")
    print(f"Доступно: {statistics['available_quantity']}")
    print(f"Недоступно: {statistics['unavailable_quantity']}")
    print(f"Доступных игр: {statistics['available_games']}")
    print(f"Игр с недоступными экземплярами: "
          f"{statistics['damaged_games']}")
    print(f"Полностью недоступных игр: "
          f"{statistics['unavailable_games']}")
    print(f"Доступность: "
          f"{statistics['availability_percent']:.2f}%")

    print("\nПроверка завершена успешно!")


if __name__ == "__main__":
    main()
