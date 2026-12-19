
package com.boardspace.models;

public enum Page {

    DASHBOARD(
            "Главная",
            "Обзор работы магазина",
            "▦"
    ),

    CATALOG(
            "Каталог",
            "Управление ассортиментом настольных игр",
            "▤"
    ),

    CUSTOMERS(
            "Клиенты",
            "Управление клиентской базой",
            "♙"
    ),

    CHECKOUT(
            "Касса",
            "Оформление покупок и управление корзиной",
            "₽"
    ),

    SALES(
            "История продаж",
            "Просмотр покупок и товарных чеков",
            "▤"
    ),

    GAME_ZONE(
            "Игровая зона",
            "Управление игровыми столами",
            "▣"
    ),

    BOOKINGS(
            "Бронирования",
            "Расписание посещений игровой зоны",
            "▧"
    ),

    SESSIONS(
            "Сессии",
            "Управление игровыми сессиями",
            "◷"
    ),

    PLAY_LIBRARY(
            "Игротека",
            "Управление игровым фондом",
            "⚄"
    ),

    REPORTS(
            "Отчёты",
            "Отчётность и аналитика",
            "▥"
    ),

    SETTINGS(
            "Настройки",
            "Параметры приложения",
            "⚙"
    );

    private final String title;
    private final String description;
    private final String icon;

    Page(
            String title,
            String description,
            String icon
    ) {
        this.title = title;
        this.description = description;
        this.icon = icon;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }
}
