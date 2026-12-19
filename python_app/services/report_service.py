
import csv

from datetime import date, datetime, timedelta
from decimal import Decimal
from pathlib import Path

from db import fetch_all, fetch_one


def validate_report_period(start_date, end_date):
   
    if type(start_date) is not date:
        raise ValueError("Некорректная начальная дата")

    if type(end_date) is not date:
        raise ValueError("Некорректная конечная дата")

    if start_date > end_date:
        raise ValueError(
            "Начальная дата не может быть позже конечной"
        )

    if (end_date - start_date).days > 3660:
        raise ValueError("Слишком большой период отчёта")

    return start_date, end_date


def get_default_period():
    
    today = date.today()

    return today.replace(day=1), today


def get_dashboard_statistics():
   
    return fetch_one("""
        SELECT
            (
                SELECT COUNT(*)
                FROM games
                WHERE is_active = TRUE
            ) AS games_count,

            (
                SELECT COALESCE(SUM(stock), 0)
                FROM games
                WHERE is_active = TRUE
            ) AS stock_quantity,

            (
                SELECT COUNT(*)
                FROM customers
                WHERE is_active = TRUE
            ) AS customers_count,

            (
                SELECT COUNT(*)
                FROM game_tables
                WHERE is_active = TRUE
            ) AS tables_count,

            (
                SELECT COUNT(*)
                FROM sessions
                WHERE status = 'active'
            ) AS occupied_tables,

            (
                SELECT COUNT(*)
                FROM bookings
                WHERE status = 'confirmed'
                    AND end_at > CURRENT_TIMESTAMP
            ) AS upcoming_bookings,

            (
                SELECT COUNT(*)
                FROM sales
                WHERE sold_at::date = CURRENT_DATE
            ) AS today_sales,

            (
                SELECT COALESCE(SUM(total_amount), 0)
                FROM v_sales
                WHERE sold_at::date = CURRENT_DATE
            ) AS today_sales_revenue,

            (
                SELECT COALESCE(SUM(total), 0)
                FROM sessions
                WHERE status = 'completed'
                    AND end_at::date = CURRENT_DATE
            ) AS today_sessions_revenue,

            (
                SELECT COUNT(*)
                FROM games
                WHERE is_active = TRUE
                    AND stock <= 3
            ) AS low_stock_games,

            (
                SELECT COALESCE(
                    SUM(available_quantity), 0
                )
                FROM v_play_library
                WHERE is_active = TRUE
            ) AS available_play_games
    """)


def get_financial_report(start_date, end_date):
   
    validate_report_period(start_date, end_date)

    return fetch_one("""
        WITH sales_data AS (
            SELECT
                COUNT(*) AS sales_count,
                COALESCE(
                    SUM(total_amount), 0
                ) AS sales_revenue,
                COALESCE(
                    SUM(total_quantity), 0
                ) AS sold_quantity,
                COALESCE(
                    ROUND(AVG(total_amount), 2), 0
                ) AS average_check
            FROM v_sales
            WHERE sold_at >= %s::date
                AND sold_at < %s::date + 1
        ),

        sessions_data AS (
            SELECT
                COUNT(*) AS sessions_count,
                COALESCE(
                    SUM(total), 0
                ) AS sessions_revenue,
                COALESCE(
                    SUM(guest_count), 0
                ) AS guests_count,
                COALESCE(
                    ROUND(AVG(total), 2), 0
                ) AS average_session_cost
            FROM sessions
            WHERE status = 'completed'
                AND end_at >= %s::date
                AND end_at < %s::date + 1
        )

        SELECT
            s.*,
            gs.*,
            s.sales_revenue + gs.sessions_revenue
                AS total_revenue
        FROM sales_data AS s
        CROSS JOIN sessions_data AS gs
    """, (
        start_date,
        end_date,
        start_date,
        end_date
    ))


def get_revenue_by_day(start_date, end_date):
    
    validate_report_period(start_date, end_date)

    return fetch_all("""
        WITH days AS (
            SELECT generate_series(
                %s::date::timestamp,
                %s::date::timestamp,
                INTERVAL '1 day'
            )::date AS report_date
        ),

        daily_sales AS (
            SELECT
                sold_at::date AS report_date,
                SUM(total_amount) AS revenue
            FROM v_sales
            WHERE sold_at >= %s::date
                AND sold_at < %s::date + 1
            GROUP BY sold_at::date
        ),

        daily_sessions AS (
            SELECT
                end_at::date AS report_date,
                SUM(total) AS revenue
            FROM sessions
            WHERE status = 'completed'
                AND end_at >= %s::date
                AND end_at < %s::date + 1
            GROUP BY end_at::date
        )

        SELECT
            d.report_date,

            COALESCE(ds.revenue, 0)
                AS sales_revenue,

            COALESCE(gs.revenue, 0)
                AS sessions_revenue,

            COALESCE(ds.revenue, 0)
                + COALESCE(gs.revenue, 0)
                AS total_revenue

        FROM days AS d

        LEFT JOIN daily_sales AS ds
            ON d.report_date = ds.report_date

        LEFT JOIN daily_sessions AS gs
            ON d.report_date = gs.report_date

        ORDER BY d.report_date
    """, (
        start_date,
        end_date,
        start_date,
        end_date,
        start_date,
        end_date
    ))


def get_top_games_report(
    start_date,
    end_date,
    limit=10
):

    validate_report_period(start_date, end_date)

    if type(limit) is not int or limit <= 0:
        raise ValueError("Некорректный размер рейтинга")

    return fetch_all("""
        SELECT
            g.id AS game_id,
            g.title,
            c.name AS category,

            SUM(si.quantity) AS sold_quantity,

            SUM(si.subtotal) AS total_revenue,

            COUNT(DISTINCT s.id) AS sales_count

        FROM sale_items AS si

        JOIN sales AS s
            ON si.sale_id = s.id

        JOIN games AS g
            ON si.game_id = g.id

        JOIN categories AS c
            ON g.category_id = c.id

        WHERE s.sold_at >= %s::date
            AND s.sold_at < %s::date + 1

        GROUP BY g.id, g.title, c.name

        ORDER BY
            sold_quantity DESC,
            total_revenue DESC,
            g.id

        LIMIT %s
    """, (
        start_date,
        end_date,
        limit
    ))


def get_category_sales_report(start_date, end_date):

    validate_report_period(start_date, end_date)

    return fetch_all("""
        SELECT
            c.id AS category_id,
            c.name AS category,

            SUM(si.quantity) AS sold_quantity,

            SUM(si.subtotal) AS total_revenue

        FROM sale_items AS si

        JOIN sales AS s
            ON si.sale_id = s.id

        JOIN games AS g
            ON si.game_id = g.id

        JOIN categories AS c
            ON g.category_id = c.id

        WHERE s.sold_at >= %s::date
            AND s.sold_at < %s::date + 1

        GROUP BY c.id, c.name

        ORDER BY total_revenue DESC, c.id
    """, (
        start_date,
        end_date
    ))


def get_payment_report(start_date, end_date):

    validate_report_period(start_date, end_date)

    return fetch_all("""
        SELECT
            payment_method,
            COUNT(*) AS sales_count,
            SUM(total_amount) AS total_revenue
        FROM v_sales
        WHERE sold_at >= %s::date
            AND sold_at < %s::date + 1
        GROUP BY payment_method
        ORDER BY total_revenue DESC
    """, (
        start_date,
        end_date
    ))


def get_table_usage_report(start_date, end_date):
    
    validate_report_period(start_date, end_date)

    return fetch_all("""
        SELECT
            t.id AS table_id,
            t.table_number,
            t.capacity,
            t.hourly_rate,

            COUNT(s.id) AS sessions_count,

            COALESCE(
                SUM(s.guest_count), 0
            ) AS guests_count,

            COALESCE(
                ROUND(
                    SUM(
                        EXTRACT(
                            EPOCH FROM (
                                s.end_at - s.start_at
                            )
                        ) / 3600
                    ), 2
                ), 0
            ) AS total_hours,

            COALESCE(
                SUM(s.total), 0
            ) AS total_revenue,

            COALESCE(
                ROUND(AVG(s.total), 2), 0
            ) AS average_session_cost

        FROM game_tables AS t

        LEFT JOIN sessions AS s
            ON s.table_id = t.id
            AND s.status = 'completed'
            AND s.end_at >= %s::date
            AND s.end_at < %s::date + 1

        GROUP BY
            t.id,
            t.table_number,
            t.capacity,
            t.hourly_rate

        ORDER BY t.table_number
    """, (
        start_date,
        end_date
    ))


def get_attendance_report(start_date, end_date):
    
    validate_report_period(start_date, end_date)

    return fetch_all("""
        WITH days AS (
            SELECT generate_series(
                %s::date::timestamp,
                %s::date::timestamp,
                INTERVAL '1 day'
            )::date AS report_date
        ),

        attendance AS (
            SELECT
                start_at::date AS report_date,

                COUNT(*) AS sessions_count,

                SUM(guest_count) AS guests_count

            FROM sessions

            WHERE start_at >= %s::date
                AND start_at < %s::date + 1

            GROUP BY start_at::date
        )

        SELECT
            d.report_date,

            COALESCE(a.sessions_count, 0)
                AS sessions_count,

            COALESCE(a.guests_count, 0)
                AS guests_count

        FROM days AS d

        LEFT JOIN attendance AS a
            ON d.report_date = a.report_date

        ORDER BY d.report_date
    """, (
        start_date,
        end_date,
        start_date,
        end_date
    ))


def get_booking_report(start_date, end_date):
    
    validate_report_period(start_date, end_date)

    return fetch_one("""
        SELECT
            COUNT(*) AS total_bookings,

            COUNT(*) FILTER (
                WHERE status = 'confirmed'
            ) AS confirmed_bookings,

            COUNT(*) FILTER (
                WHERE status = 'completed'
            ) AS completed_bookings,

            COUNT(*) FILTER (
                WHERE status = 'cancelled'
            ) AS cancelled_bookings,

            COALESCE(
                ROUND(
                    COUNT(*) FILTER (
                        WHERE status = 'cancelled'
                    ) * 100.0
                    / NULLIF(COUNT(*), 0),
                    2
                ), 0
            ) AS cancellation_percent

        FROM bookings

        WHERE start_at >= %s::date
            AND start_at < %s::date + 1
    """, (
        start_date,
        end_date
    ))


def get_inventory_report(low_stock_threshold=3):
    """Возвращает текущее состояние склада."""

    if (
        type(low_stock_threshold) is not int
        or low_stock_threshold < 0
    ):
        raise ValueError("Некорректный порог остатков")

    return fetch_all("""
        SELECT
            g.id AS game_id,
            g.title,
            c.name AS category,
            g.price,
            g.stock,

            g.price * g.stock AS stock_value,

            CASE
                WHEN g.stock = 0 THEN 'out_of_stock'
                WHEN g.stock <= %s THEN 'low_stock'
                ELSE 'in_stock'
            END AS stock_status

        FROM games AS g

        JOIN categories AS c
            ON g.category_id = c.id

        WHERE g.is_active = TRUE

        ORDER BY g.stock, g.title
    """, (low_stock_threshold,))


def get_inventory_statistics(low_stock_threshold=3):

    if (
        type(low_stock_threshold) is not int
        or low_stock_threshold < 0
    ):
        raise ValueError("Некорректный порог остатков")

    return fetch_one("""
        SELECT
            COUNT(*) AS games_count,

            COALESCE(
                SUM(stock), 0
            ) AS total_stock,

            COALESCE(
                SUM(price * stock), 0
            ) AS total_stock_value,

            COUNT(*) FILTER (
                WHERE stock = 0
            ) AS out_of_stock_count,

            COUNT(*) FILTER (
                WHERE stock > 0
                    AND stock <= %s
            ) AS low_stock_count

        FROM games

        WHERE is_active = TRUE
    """, (low_stock_threshold,))


def get_customer_activity_report(start_date, end_date):

    validate_report_period(start_date, end_date)

    return fetch_all("""
        WITH customer_sales AS (
            SELECT
                customer_id,
                COUNT(*) AS sales_count,
                SUM(total_amount) AS purchases_total
            FROM v_sales
            WHERE customer_id IS NOT NULL
                AND sold_at >= %s::date
                AND sold_at < %s::date + 1
            GROUP BY customer_id
        ),

        customer_sessions AS (
            SELECT
                customer_id,
                COUNT(*) AS sessions_count,
                SUM(total) AS sessions_total
            FROM sessions
            WHERE customer_id IS NOT NULL
                AND status = 'completed'
                AND end_at >= %s::date
                AND end_at < %s::date + 1
            GROUP BY customer_id
        )

        SELECT
            c.id AS customer_id,
            c.full_name,
            c.is_active,

            COALESCE(cs.sales_count, 0)
                AS sales_count,

            COALESCE(cs.purchases_total, 0)
                AS purchases_total,

            COALESCE(gs.sessions_count, 0)
                AS sessions_count,

            COALESCE(gs.sessions_total, 0)
                AS sessions_total,

            COALESCE(cs.purchases_total, 0)
                + COALESCE(gs.sessions_total, 0)
                AS total_spent

        FROM customers AS c

        LEFT JOIN customer_sales AS cs
            ON c.id = cs.customer_id

        LEFT JOIN customer_sessions AS gs
            ON c.id = gs.customer_id

        ORDER BY total_spent DESC, c.full_name
    """, (
        start_date,
        end_date,
        start_date,
        end_date
    ))


def _format_csv_value(value):
    """Подготавливает значение для записи в CSV."""

    if value is None:
        return ""

    if isinstance(value, Decimal):
        return format(value, "f").replace(".", ",")

    if isinstance(value, datetime):
        return value.strftime("%d.%m.%Y %H:%M:%S")

    if isinstance(value, date):
        return value.strftime("%d.%m.%Y")

    if isinstance(value, bool):
        return "Да" if value else "Нет"

    if isinstance(value, str):
        if value.lstrip().startswith(
            ("=", "+", "-", "@")
        ):
            return "'" + value

    return value


def export_report_to_csv(
    rows,
    file_path,
    column_names=None
):

    if not rows:
        raise ValueError("Нет данных для экспорта")

    if not all(isinstance(row, dict) for row in rows):
        raise ValueError("Некорректный формат отчёта")

    file_path = Path(file_path)

    if file_path.suffix.lower() != ".csv":
        file_path = file_path.with_suffix(".csv")

    file_path.parent.mkdir(
        parents=True,
        exist_ok=True
    )

    columns = list(rows[0].keys())

    column_names = column_names or {}

    with file_path.open(
        "w",
        encoding="utf-8-sig",
        newline=""
    ) as file:

        writer = csv.writer(
            file,
            delimiter=";"
        )

        writer.writerow([
            column_names.get(column, column)
            for column in columns
        ])

        for row in rows:
            writer.writerow([
                _format_csv_value(row.get(column))
                for column in columns
            ])

    return file_path.resolve()

