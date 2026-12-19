package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.models.DashboardData;
import com.boardspace.services.DashboardService;

import com.fasterxml.jackson.databind.JsonNode;

import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DashboardView extends ScrollPane {

    private final DashboardService service;
    private final VBox content;

    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("dd.MM");

    private record DashboardSnapshot(
            DashboardData dashboard,
            JsonNode revenue,
            JsonNode tables
    ) {
    }

    public DashboardView(ApiClient apiClient) {

        service = new DashboardService(apiClient);

        getStyleClass().add("dashboard-scroll");

        setFitToWidth(true);

        setHbarPolicy(
                ScrollBarPolicy.NEVER
        );

        setVbarPolicy(
                ScrollBarPolicy.AS_NEEDED
        );

        content = new VBox(20);

        content.getStyleClass().add(
                "page-container"
        );

        setContent(content);

        loadData();
    }

    private void createHeading() {

        Label title = new Label("Главная");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Обзор работы магазина и игровой зоны"
        );

        description.getStyleClass().add(
                "page-description"
        );

        content.getChildren().add(
                new VBox(6, title, description)
        );
    }

    private void loadData() {

        content.getChildren().clear();

        createHeading();

        ProgressIndicator progress =
                new ProgressIndicator();

        progress.setMaxSize(42, 42);

        Label message = new Label(
                "Загрузка данных..."
        );

        message.getStyleClass().add(
                "page-description"
        );

        VBox loading = new VBox(
                15,
                progress,
                message
        );

        loading.setAlignment(Pos.CENTER);

        loading.setMinHeight(250);

        loading.getStyleClass().add(
                "content-card"
        );

        content.getChildren().add(loading);

        Task<DashboardSnapshot> task =
                new Task<>() {

            @Override
            protected DashboardSnapshot call() {

                return new DashboardSnapshot(
                        service.getDashboard(),
                        service.getRevenue(),
                        service.getTables()
                );
            }
        };

        task.setOnSucceeded(event -> {

            try {
                renderDashboard(task.getValue());

            } catch (RuntimeException error) {

                showError(error);
            }
        });

        task.setOnFailed(event ->
                showError(task.getException())
        );

        Thread thread = new Thread(
                task,
                "boardspace-dashboard-loader"
        );

        thread.setDaemon(true);
        thread.start();
    }

    private void renderDashboard(
            DashboardSnapshot snapshot
    ) {

        content.getChildren().clear();

        createHeading();

        content.getChildren().addAll(
                createMetrics(snapshot.dashboard(), snapshot.tables()),
                createRevenueChart(snapshot.revenue()),
                createGameZone(snapshot.tables())
        );
    }

    
    private GridPane createMetrics(
            DashboardData data,
            JsonNode tableRows
    ) {

        GridPane grid = createGrid(2);

        int availableTables = 0;

        for (JsonNode table : tableRows) {

            if ("available".equals(
                    table.path("status").asText()
            )) {
                availableTables++;
            }
        }

        MetricCard revenue = new MetricCard(
                "Выручка за сегодня",
                formatMoney(data.todayTotalRevenue()),
                "₽",
                "Продажи и игровая зона"
        );

        MetricCard games = new MetricCard(
                "Игры в каталоге",
                String.valueOf(data.gamesCount()),
                "▤",
                "Активные позиции ассортимента"
        );

        MetricCard customers = new MetricCard(
                "Клиенты",
                String.valueOf(data.customersCount()),
                "♙",
                "Активные зарегистрированные клиенты"
        );

        MetricCard tables = new MetricCard(
                "Свободные столы",
                availableTables + " / " + data.tablesCount(),
                "▣",
                "Доступно в игровой зоне"
        );

        MetricCard occupied = new MetricCard(
                "Занятые столы",
                String.valueOf(data.occupiedTables()),
                "◷",
                "Столы с активными сессиями"
        );

        MetricCard bookings = new MetricCard(
                "Бронирования",
                String.valueOf(data.upcomingBookings()),
                "▧",
                "Предстоящие бронирования"
        );

        MetricCard stock = new MetricCard(
                "Товарные остатки",
                String.valueOf(data.stockQuantity()),
                "▦",
                "Экземпляров на складе"
        );

        MetricCard sales = new MetricCard(
                "Продажи за сегодня",
                String.valueOf(data.todaySales()),
                "✓",
                "Оформлено покупок сегодня"
        );

        MetricCard lowStock = new MetricCard(
                "Низкий остаток",
                String.valueOf(data.lowStockGames()),
                "!",
                "Товары, требующие пополнения"
        );

        MetricCard library = new MetricCard(
                "Игротека",
                String.valueOf(data.availablePlayGames()),
                "⚄",
                "Доступные экземпляры игр"
        );

        grid.add(revenue, 0, 0);
        grid.add(games, 1, 0);

        grid.add(customers, 0, 1);
        grid.add(tables, 1, 1);

        grid.add(occupied, 0, 2);
        grid.add(bookings, 1, 2);

        grid.add(stock, 0, 3);
        grid.add(sales, 1, 3);

        grid.add(lowStock, 0, 4);
        grid.add(library, 1, 4);

        return grid;
    }


    private VBox createRevenueChart(
            JsonNode rows
    ) {

        if (!rows.isArray()) {
            throw new IllegalStateException(
                    "Некорректный формат отчёта выручки"
            );
        }

        Label title = new Label(
                "Динамика выручки"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label subtitle = new Label(
                "Последние 7 календарных дней"
        );

        subtitle.getStyleClass().add(
                "page-description"
        );

        CategoryAxis xAxis =
                new CategoryAxis();

        NumberAxis yAxis =
                new NumberAxis();

        yAxis.setLabel("Выручка, ₽");

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setAnimated(false);

        chart.setLegendVisible(true);

        chart.setPrefHeight(280);

        chart.setCategoryGap(14);

        chart.setBarGap(3);

        chart.getStyleClass().add(
                "revenue-chart"
        );

        XYChart.Series<String, Number> sales =
                new XYChart.Series<>();

        sales.setName("Продажи игр");

        XYChart.Series<String, Number> sessions =
                new XYChart.Series<>();

        sessions.setName("Игровая зона");

        for (JsonNode row : rows) {

            String date = LocalDate.parse(
                    row.path("report_date").asText()
            ).format(dateFormat);

            BigDecimal salesRevenue =
                    new BigDecimal(
                            row.path("sales_revenue")
                                    .asText("0")
                    );

            BigDecimal sessionsRevenue =
                    new BigDecimal(
                            row.path("sessions_revenue")
                                    .asText("0")
                    );

            sales.getData().add(
                    new XYChart.Data<>(
                            date,
                            salesRevenue
                    )
            );

            sessions.getData().add(
                    new XYChart.Data<>(
                            date,
                            sessionsRevenue
                    )
            );
        }

        chart.getData().add(sales);
        chart.getData().add(sessions);

        VBox card = new VBox(
                10,
                title,
                subtitle,
                chart
        );

        card.getStyleClass().add(
                "content-card"
        );

        return card;
    }

    private VBox createGameZone(
            JsonNode tables
    ) {

        if (!tables.isArray()) {
            throw new IllegalStateException(
                    "Некорректный формат списка столов"
            );
        }

        Label title = new Label(
                "Состояние игровой зоны"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label subtitle = new Label(
                "Текущая доступность игровых столов"
        );

        subtitle.getStyleClass().add(
                "page-description"
        );

        GridPane grid = createGrid(3);

        int index = 0;

        for (JsonNode table : tables) {

            grid.add(
                    createTableCard(table),
                    index % 3,
                    index / 3
            );

            index++;
        }

        VBox card = new VBox(
                12,
                title,
                subtitle,
                grid
        );

        card.getStyleClass().add(
                "content-card"
        );

        return card;
    }

    private VBox createTableCard(
            JsonNode table
    ) {

        int number = table
                .path("table_number")
                .asInt();

        int capacity = table
                .path("capacity")
                .asInt();

        String status = table
                .path("status")
                .asText("unknown");

        String statusText = switch (status) {

            case "available" -> "Свободен";
            case "occupied" -> "Занят";
            case "reserved" -> "Забронирован";
            case "unavailable" -> "Недоступен";

            default -> "Неизвестно";
        };

        Label icon = new Label("▣");

        icon.getStyleClass().add(
                "table-icon"
        );

        Label title = new Label(
                "Стол №" + number
        );

        title.getStyleClass().add(
                "table-title"
        );

        Label state = new Label(
                statusText
        );

        state.getStyleClass().add(
                "table-status"
        );

        Label seats = new Label(
                "Мест: " + capacity
        );

        seats.getStyleClass().add(
                "metric-description"
        );

        VBox card = new VBox(
                6,
                icon,
                title,
                state,
                seats
        );

        card.setAlignment(Pos.CENTER);

        card.setMaxWidth(Double.MAX_VALUE);

        card.getStyleClass().add(
                "table-card"
        );

        card.getStyleClass().add(
                switch (status) {

                    case "available" ->
                            "table-available";

                    case "occupied" ->
                            "table-occupied";

                    case "reserved" ->
                            "table-reserved";

                    default ->
                            "table-unavailable";
                }
        );

        return card;
    }

    private GridPane createGrid(
            int columns
    ) {

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        for (int i = 0; i < columns; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(
                    100.0 / columns
            );

            column.setHgrow(
                    Priority.ALWAYS
            );

            column.setFillWidth(true);

            grid.getColumnConstraints().add(
                    column
            );
        }

        return grid;
    }

    private String formatMoney(
            BigDecimal value
    ) {

        if (value == null) {
            return "—";
        }

        return currencyFormat.format(value);
    }

    private void showError(
            Throwable error
    ) {

        content.getChildren().clear();

        createHeading();

        Label title = new Label(
                "Не удалось загрузить данные"
        );

        title.getStyleClass().add(
                "section-title"
        );

        Label message = new Label(
                error == null
                        ? "Неизвестная ошибка"
                        : error.getMessage()
        );

        message.setWrapText(true);

        message.getStyleClass().add(
                "page-description"
        );

        Button retry = new Button(
                "Повторить попытку"
        );

        retry.getStyleClass().add(
                "button-primary"
        );

        retry.setOnAction(
                event -> loadData()
        );

        VBox card = new VBox(
                15,
                title,
                message,
                retry
        );

        card.setAlignment(Pos.CENTER);

        card.setMinHeight(250);

        card.getStyleClass().add(
                "content-card"
        );

        content.getChildren().add(card);
    }
}
