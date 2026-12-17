
import psycopg

from config import APP_NAME, APP_VERSION
from db import test_connection, fetch_all, fetch_one


def main():
    print("=" * 60)
    print(f"{APP_NAME} v{APP_VERSION}")
    print("Информационная система магазина настольных игр")
    print("=" * 60)

    try:
        info = test_connection()

        print("\nПодключение к PostgreSQL успешно!")
        print(f"База данных: {info['database_name']}")
        print(f"Пользователь: {info['username']}")
        print(f"Сервер: {info['server_version']}")

        statistics = fetch_one("""
            SELECT
                (SELECT COUNT(*) FROM games) AS games,
                (SELECT COUNT(*) FROM customers) AS customers,
                (SELECT COUNT(*) FROM game_tables) AS tables,
                (SELECT COUNT(*) FROM bookings) AS bookings,
                (SELECT COUNT(*) FROM sales) AS sales
        """)

        print("\nСтатистика BoardSpace:")
        print(f"Настольных игр: {statistics['games']}")
        print(f"Клиентов: {statistics['customers']}")
        print(f"Игровых столов: {statistics['tables']}")
        print(f"Бронирований: {statistics['bookings']}")
        print(f"Продаж: {statistics['sales']}")

        games = fetch_all("""
            SELECT title, price, stock
            FROM games
            ORDER BY title
        """)

        print("\nКаталог настольных игр:")
        print("-" * 60)

        for game in games:
            print(
                f"{game['title']:<25}"
                f"{game['price']:>10.2f} руб."
                f"{game['stock']:>5} шт."
            )

        print("-" * 60)
        print("\nПроверка завершена успешно!")

    except (psycopg.Error, ValueError) as error:
        print("\nОшибка подключения или выполнения запроса:")
        print(error)


if __name__ == "__main__":
    main()
