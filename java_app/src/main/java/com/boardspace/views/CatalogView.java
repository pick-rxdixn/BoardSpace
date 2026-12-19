
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.GameDialog;
import com.boardspace.dialogs.StockDialog;
import com.boardspace.models.Category;
import com.boardspace.models.Game;
import com.boardspace.services.CatalogService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class CatalogView extends VBox {

    private final CatalogService service;

    private final TableView<Game> table =
            new TableView<>();

    private final TextField search =
            new TextField();

    private final ComboBox<Category> category =
            new ComboBox<>();

    private final TextField minPrice =
            new TextField();

    private final TextField maxPrice =
            new TextField();

    private final CheckBox activeOnly =
            new CheckBox("Только активные");

    private final Label status =
            new Label();

    private final MetricCard gamesMetric =
            new MetricCard(
                    "Товарные позиции", "—", "▤",
                    "По текущему фильтру"
            );

    private final MetricCard stockMetric =
            new MetricCard(
                    "На складе", "—", "▦",
                    "Экземпляров"
            );

    private final MetricCard lowStockMetric =
            new MetricCard(
                    "Низкий остаток", "—", "!",
                    "Не более 5 экземпляров"
            );

    private List<Category> categories = List.of();

    private boolean busy;

    private final NumberFormat money =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public CatalogView(ApiClient apiClient) {

        service = new CatalogService(apiClient);

        getStyleClass().add("page-container");
        setSpacing(16);

        getChildren().addAll(
                createHeading(),
                createMetrics(),
                createFilters(),
                createTable(),
                createActions(),
                status
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadCategories();
    }

    private HBox createHeading() {

        Label title = new Label("Каталог");
        title.getStyleClass().add("page-title");

        Label description = new Label(
                "Управление ассортиментом настольных игр"
        );

        description.getStyleClass().add(
                "page-description"
        );

        VBox heading = new VBox(
                6, title, description
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = new Button("+ Добавить игру");

        add.getStyleClass().add("button-primary");
        add.setOnAction(event -> addGame());

        HBox row = new HBox(
                12, heading, spacer, add
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private HBox createMetrics() {

        HBox row = new HBox(
                12,
                gamesMetric,
                stockMetric,
                lowStockMetric
        );

        for (var card : row.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        return row;
    }

    private VBox createFilters() {

        search.setPromptText("Поиск игры...");
        search.setOnAction(event -> loadGames());

        category.setPromptText("Все категории");
        category.setPrefWidth(190);

        minPrice.setPromptText("Цена от");
        minPrice.setPrefWidth(100);

        maxPrice.setPromptText("Цена до");
        maxPrice.setPrefWidth(100);

        activeOnly.setSelected(true);

        Button apply = new Button("Найти");
        apply.getStyleClass().add("button-primary");

        apply.setOnAction(event -> loadGames());

        Button reset = new Button("Сбросить");
        reset.getStyleClass().add("button-secondary");

        reset.setOnAction(event -> {

            search.clear();
            category.setValue(null);
            minPrice.clear();
            maxPrice.clear();
            activeOnly.setSelected(true);

            loadGames();
        });

        HBox firstRow = new HBox(
                10, search, category
        );

        HBox.setHgrow(search, Priority.ALWAYS);

        FlowPane secondRow = new FlowPane(
                10, 10,
                minPrice,
                maxPrice,
                activeOnly,
                apply,
                reset
        );

        secondRow.setAlignment(Pos.CENTER_LEFT);

        VBox filters = new VBox(
                12, firstRow, secondRow
        );

        filters.getStyleClass().add("filter-panel");

        return filters;
    }

    private TableView<Game> createTable() {

        table.getStyleClass().add("data-table");

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("Игры не найдены")
        );

        table.setMinHeight(150);

        table.getColumns().add(
                column("Название", 155, Game::title)
        );

        table.getColumns().add(
                column("Категория", 125, Game::categoryName)
        );

        table.getColumns().add(
                column("Игроки", 65, Game::getPlayersRange)
        );

        table.getColumns().add(
                column("Возраст", 65, Game::getAgeLabel)
        );

        table.getColumns().add(
                column("Цена", 95,
                        game -> money.format(game.price()))
        );

        table.getColumns().add(
                column("Остаток", 70, Game::stock)
        );

        table.getColumns().add(
                column("Статус", 90, Game::getStatusLabel)
        );

        table.setRowFactory(view -> {

            TableRow<Game> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()
                        && !busy) {

                    editGame();
                }
            });

            return row;
        });

        return table;
    }

    private <T> TableColumn<Game, T> column(
            String name,
            double width,
            Function<Game, T> getter
    ) {

        TableColumn<Game, T> column =
                new TableColumn<>(name);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        getter.apply(cell.getValue())
                )
        );

        return column;
    }

    private FlowPane createActions() {

        Button edit = new Button("Редактировать");
        Button stock = new Button("Изменить остаток");
        Button activate = new Button("Активировать");
        Button deactivate = new Button("В архив");

        for (Button button : List.of(
                edit, stock, activate, deactivate
        )) {

            button.getStyleClass().add(
                    "button-secondary"
            );
        }

        edit.setOnAction(event -> editGame());
        stock.setOnAction(event -> changeStock());

        activate.setOnAction(
                event -> changeActivity(true)
        );

        deactivate.setOnAction(
                event -> changeActivity(false)
        );

        return new FlowPane(
                10, 10,
                edit, stock, activate, deactivate
        );
    }

    private void loadCategories() {

        setBusy(true);

        AsyncExecutor.execute(

                service::getCategories,

                result -> {

                    categories = result;

                    category.setItems(
                            FXCollections.observableArrayList(
                                    categories
                            )
                    );

                    setBusy(false);
                    loadGames();
                },

                this::showError
        );
    }

    private void loadGames() {

        if (busy) {
            return;
        }

        BigDecimal min;
        BigDecimal max;

        try {

            min = parsePrice(minPrice.getText());
            max = parsePrice(maxPrice.getText());

            if (min != null && max != null
                    && min.compareTo(max) > 0) {

                throw new IllegalArgumentException(
                        "Минимальная цена больше максимальной"
                );
            }

        } catch (IllegalArgumentException ex) {

            AlertUtils.warning(
                    "Ошибка фильтра",
                    ex.getMessage()
            );

            return;
        }

        String query = search.getText();

        Integer categoryId = category.getValue() == null
                ? null
                : category.getValue().id();

        boolean onlyActive = activeOnly.isSelected();

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getGames(
                        query,
                        categoryId,
                        min,
                        max,
                        onlyActive
                ),

                games -> {

                    table.setItems(
                            FXCollections.observableArrayList(
                                    games
                            )
                    );

                    updateMetrics(games);

                    setBusy(false);

                    status.setText(
                            "Найдено игр: " + games.size()
                    );
                },

                this::showError
        );
    }

    private BigDecimal parsePrice(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        BigDecimal result;

        try {

            result = new BigDecimal(
                    value.trim().replace(",", ".")
            );

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Введите корректную цену"
            );
        }

        if (result.signum() < 0) {

            throw new IllegalArgumentException(
                    "Цена не может быть отрицательной"
            );
        }

        return result;
    }

    private void updateMetrics(List<Game> games) {

        long stock = games.stream()
                .mapToLong(Game::stock)
                .sum();

        long lowStock = games.stream()
                .filter(Game::active)
                .filter(game -> game.stock() <= 5)
                .count();

        gamesMetric.setValue(
                String.valueOf(games.size())
        );

        stockMetric.setValue(
                String.valueOf(stock)
        );

        lowStockMetric.setValue(
                String.valueOf(lowStock)
        );
    }

    private Game selectedGame() {

        Game game = table.getSelectionModel()
                .getSelectedItem();

        if (game == null) {

            AlertUtils.warning(
                    "Выбор игры",
                    "Выберите игру в таблице"
            );
        }

        return game;
    }

    private void addGame() {

        if (busy) {
            return;
        }

        new GameDialog(categories, null)
                .showAndWait()
                .ifPresent(data ->
                        executeMutation(
                                () -> service.addGame(data)
                        )
                );
    }

    private void editGame() {

        if (busy) {
            return;
        }

        Game game = selectedGame();

        if (game == null) {
            return;
        }

        new GameDialog(categories, game)
                .showAndWait()
                .ifPresent(data ->
                        executeMutation(
                                () -> service.updateGame(
                                        game.id(), data
                                )
                        )
                );
    }

    private void changeStock() {

        if (busy) {
            return;
        }

        Game game = selectedGame();

        if (game == null) {
            return;
        }

        if (!game.active()) {

            AlertUtils.warning(
                    "Изменение остатка",
                    "Сначала активируйте игру"
            );

            return;
        }

        new StockDialog(game)
                .showAndWait()
                .ifPresent(amount ->
                        executeMutation(
                                () -> service.changeStock(
                                        game.id(), amount
                                )
                        )
                );
    }

    private void changeActivity(boolean activate) {

        if (busy) {
            return;
        }

        Game game = selectedGame();

        if (game == null || game.active() == activate) {
            return;
        }

        String action = activate
                ? "Активировать"
                : "Переместить в архив";

        if (!AlertUtils.confirm(
                action,
                action + " игру «" + game.title() + "»?"
        )) {
            return;
        }

        executeMutation(() -> {

            if (activate) {
                service.activateGame(game.id());
            } else {
                service.deactivateGame(game.id());
            }
        });
    }

    private void executeMutation(Runnable operation) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> {
                    operation.run();
                    return true;
                },

                result -> {

                    setBusy(false);
                    loadGames();
                },

                this::showError
        );
    }

    private void setBusy(boolean value) {

        busy = value;
        setDisable(value);

        status.setText(
                value ? "Загрузка данных..." : ""
        );
    }

    private void showError(Throwable error) {

        setBusy(false);

        status.setText(
                "Не удалось выполнить операцию"
        );

        AlertUtils.error(error);
    }
}
