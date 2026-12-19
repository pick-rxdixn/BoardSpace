
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.PlayGameDialog;
import com.boardspace.dialogs.PlayGameQuantityDialog;
import com.boardspace.dialogs.PlayGameNotesDialog;
import com.boardspace.models.Category;
import com.boardspace.models.PlayGame;
import com.boardspace.models.PlayLibraryStatistics;
import com.boardspace.services.CatalogService;
import com.boardspace.services.PlayLibraryService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.function.Function;

public final class PlayLibraryView extends ScrollPane {

    private final PlayLibraryService service;
    private final CatalogService catalogService;

    private final VBox content = new VBox(16);

    private final TableView<PlayGame> table =
            new TableView<>();

    private final TextField searchField =
            new TextField();

    private final ComboBox<Category> categoryFilter =
            new ComboBox<>();

    private final CheckBox availableOnly =
            new CheckBox("Только доступные");

    private final CheckBox activeOnly =
            new CheckBox("Только активные");

    private final Label statusLabel =
            new Label();

    private final Button detailsButton =
            new Button("Подробнее");

    private final Button quantityButton =
            new Button("Изменить количество");

    private final Button notesButton =
            new Button("Примечание");

    private final Button archiveButton =
            new Button("В архив");

    private final Button activateButton =
            new Button("Восстановить");

    private final MetricCard gamesMetric =
            new MetricCard(
                    "Наименований игр",
                    "—",
                    "▤",
                    "Каталог игротеки"
            );

    private final MetricCard totalMetric =
            new MetricCard(
                    "Всего экземпляров",
                    "—",
                    "▦",
                    "Общее количество"
            );

    private final MetricCard availableMetric =
            new MetricCard(
                    "Доступно",
                    "—",
                    "✓",
                    "Для посетителей"
            );

    private final MetricCard unavailableMetric =
            new MetricCard(
                    "Недоступно",
                    "—",
                    "!",
                    "Требуют внимания"
            );

    private final ProgressBar availabilityBar =
            new ProgressBar(0);

    private final Label availabilityLabel =
            new Label("—");

    private boolean busy;

    public PlayLibraryView(ApiClient apiClient) {

        service = new PlayLibraryService(apiClient);

        catalogService =
                new CatalogService(apiClient);

        configurePage();

        content.getChildren().addAll(
                createHeading(),
                createMetrics(),
                createAvailabilityPanel(),
                createFilters(),
                createTable(),
                createActions(),
                statusLabel
        );

        setContent(content);

        updateActionButtons();

        initializeData();
    }

    private void configurePage() {

        getStyleClass().add("game-zone-scroll");

        setFitToWidth(true);
        setFitToHeight(false);
        setPannable(true);

        setMinWidth(0);
        setMinHeight(0);

        setMaxWidth(Double.MAX_VALUE);
        setMaxHeight(Double.MAX_VALUE);

        setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        content.getStyleClass().add(
                "page-container"
        );

        content.setAlignment(Pos.TOP_LEFT);

        content.setMaxWidth(Double.MAX_VALUE);
    }

    private HBox createHeading() {

        Label title = new Label("Игротека");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Настольные игры для посетителей "
                + "игровой зоны"
        );

        description.getStyleClass().add(
                "page-description"
        );

        description.setWrapText(true);

        VBox heading = new VBox(
                6,
                title,
                description
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button addButton =
                new Button("+ Добавить игру");

        addButton.getStyleClass().add(
                "button-primary"
        );

        addButton.setOnAction(
                event -> openAddDialog()
        );

        HBox row = new HBox(
                12,
                heading,
                spacer,
                addButton
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private GridPane createMetrics() {

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(50);

            column.setHgrow(Priority.ALWAYS);

            column.setFillWidth(true);

            grid.getColumnConstraints()
                    .add(column);
        }

        grid.add(gamesMetric, 0, 0);
        grid.add(totalMetric, 1, 0);
        grid.add(availableMetric, 0, 1);
        grid.add(unavailableMetric, 1, 1);

        return grid;
    }

    private VBox createAvailabilityPanel() {

        Label title = new Label(
                "Доступность игротеки"
        );

        title.getStyleClass().add(
                "library-availability-title"
        );

        availabilityLabel.getStyleClass().add(
                "library-availability-value"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox heading = new HBox(
                10,
                title,
                spacer,
                availabilityLabel
        );

        heading.setAlignment(Pos.CENTER_LEFT);

        availabilityBar.setMaxWidth(
                Double.MAX_VALUE
        );

        availabilityBar.setPrefHeight(12);

        availabilityBar.getStyleClass().add(
                "library-availability-bar"
        );

        Label description = new Label(
                "Доля доступных экземпляров "
                + "от общего количества"
        );

        description.getStyleClass().add(
                "page-description"
        );

        description.setWrapText(true);

        VBox panel = new VBox(
                10,
                heading,
                availabilityBar,
                description
        );

        panel.getStyleClass().add(
                "library-availability-panel"
        );

        return panel;
    }

    private FlowPane createFilters() {

        searchField.setPromptText(
                "Название настольной игры"
        );

        searchField.setPrefWidth(220);

        searchField.setOnAction(
                event -> loadData()
        );

        categoryFilter.setPromptText(
                "Все категории"
        );

        categoryFilter.setPrefWidth(170);

        activeOnly.setSelected(true);

        availableOnly.setSelected(false);

        Button searchButton =
                new Button("Найти");

        searchButton.getStyleClass().add(
                "button-primary"
        );

        searchButton.setOnAction(
                event -> loadData()
        );

        Button resetButton =
                new Button("Сбросить");

        resetButton.getStyleClass().add(
                "button-secondary"
        );

        resetButton.setOnAction(
                event -> {

                    searchField.clear();

                    categoryFilter.setValue(null);

                    availableOnly.setSelected(false);

                    activeOnly.setSelected(true);

                    loadData();
                }
        );

        FlowPane filters = new FlowPane();

        filters.setHgap(10);
        filters.setVgap(10);

        filters.setAlignment(Pos.CENTER_LEFT);

        filters.getStyleClass().add(
                "filter-panel"
        );

        filters.getChildren().addAll(
                searchField,
                categoryFilter,
                availableOnly,
                activeOnly,
                searchButton,
                resetButton
        );

        return filters;
    }

    private TableView<PlayGame> createTable() {

        table.getStyleClass().add(
                "data-table"
        );

        table.setPrefHeight(390);

        table.setPlaceholder(
                new Label("Игры не найдены")
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.getSelectionModel()
                .setSelectionMode(
                        SelectionMode.SINGLE
                );

        table.getColumns().add(
                createColumn(
                        "Название",
                        PlayGame::title,
                        150
                )
        );

        table.getColumns().add(
                createColumn(
                        "Категория",
                        PlayGame::category,
                        120
                )
        );

        table.getColumns().add(
                createColumn(
                        "Игроки",
                        PlayGame::getPlayersRange,
                        60
                )
        );

        table.getColumns().add(
                createColumn(
                        "Возраст",
                        PlayGame::getAgeLabel,
                        60
                )
        );

        table.getColumns().add(
                createColumn(
                        "Время",
                        PlayGame::getDurationLabel,
                        75
                )
        );

        table.getColumns().add(
                createColumn(
                        "Всего",
                        game -> String.valueOf(
                                game.quantity()
                        ),
                        55
                )
        );

        table.getColumns().add(
                createQuantityColumn(
                        "Доступно",
                        game -> game.availableQuantity(),
                        "#059669",
                        80
                )
        );

        table.getColumns().add(
                createQuantityColumn(
                        "Недоступно",
                        game -> game.unavailableQuantity(),
                        "#D97706",
                        90
                )
        );

        TableColumn<PlayGame, String> statusColumn =
                createColumn(
                        "Статус",
                        PlayGame::getStatusLabel,
                        130
                );

        statusColumn.setCellFactory(
                column -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            String item,
                            boolean empty
                    ) {

                        super.updateItem(item, empty);

                        setText(empty ? null : item);

                        setStyle("");

                        if (empty || item == null) {
                            return;
                        }

                        String color = switch (item) {

                            case "Доступна" ->
                                    "#059669";

                            case "Частично доступна" ->
                                    "#D97706";

                            case "Недоступна" ->
                                    "#DC2626";

                            default ->
                                    "#64748B";
                        };

                        setStyle(
                                "-fx-text-fill: "
                                + color
                                + "; -fx-font-weight: bold;"
                        );
                    }
                }
        );

        table.getColumns().add(statusColumn);

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateActionButtons()
                );

        table.setRowFactory(
                view -> {

                    TableRow<PlayGame> row =
                            new TableRow<>();

                    row.setOnMouseClicked(
                            event -> {

                                if (event.getClickCount() == 2
                                        && !row.isEmpty()
                                        && !busy) {

                                    showDetails(row.getItem());
                                }
                            }
                    );

                    return row;
                }
        );

        return table;
    }

    private TableColumn<PlayGame, String> createColumn(
            String title,
            Function<PlayGame, String> extractor,
            double width
    ) {

        TableColumn<PlayGame, String> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        extractor.apply(
                                cell.getValue()
                        )
                )
        );

        return column;
    }

    private TableColumn<PlayGame, Number>
            createQuantityColumn(
                    String title,
                    Function<PlayGame, Integer> extractor,
                    String color,
                    double width
            ) {

        TableColumn<PlayGame, Number> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell ->
                        new javafx.beans.property
                                .ReadOnlyIntegerWrapper(
                                        extractor.apply(
                                                cell.getValue()
                                        )
                                )
        );

        column.setCellFactory(
                col -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            Number item,
                            boolean empty
                    ) {

                        super.updateItem(item, empty);

                        setStyle("");

                        if (empty || item == null) {

                            setText(null);

                            return;
                        }

                        setText(item.toString());

                        setAlignment(Pos.CENTER);

                        setStyle(
                                "-fx-font-weight: bold;"
                                + "-fx-text-fill: "
                                + (item.intValue() > 0
                                        ? color
                                        : "#94A3B8")
                                + ";"
                        );
                    }
                }
        );

        return column;
    }

    private FlowPane createActions() {

        detailsButton.getStyleClass().add(
                "button-secondary"
        );

        quantityButton.getStyleClass().add(
                "button-primary"
        );

        notesButton.getStyleClass().add(
                "button-secondary"
        );

        archiveButton.getStyleClass().add(
                "button-secondary"
        );

        activateButton.getStyleClass().add(
                "button-secondary"
        );

        detailsButton.setOnAction(
                event -> {

                    PlayGame game = getSelectedGame();

                    if (game != null) {
                        showDetails(game);
                    }
                }
        );

        quantityButton.setOnAction(
                event -> {

                    PlayGame game = getSelectedGame();

                    if (game != null) {
                        openQuantityDialog(game);
                    }
                }
        );

        notesButton.setOnAction(
                event -> {

                    PlayGame game = getSelectedGame();

                    if (game != null) {
                        openNotesDialog(game);
                    }
                }
        );

        archiveButton.setOnAction(
                event -> {

                    PlayGame game = getSelectedGame();

                    if (game != null) {
                        archiveGame(game);
                    }
                }
        );

        activateButton.setOnAction(
                event -> {

                    PlayGame game = getSelectedGame();

                    if (game != null) {
                        activateGame(game);
                    }
                }
        );

        Button refreshButton =
                new Button("Обновить");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadData()
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(10);
        actions.setVgap(10);

        actions.setAlignment(Pos.CENTER_RIGHT);

        actions.getChildren().addAll(
                detailsButton,
                quantityButton,
                notesButton,
                archiveButton,
                activateButton,
                refreshButton
        );

        return actions;
    }

    private PlayGame getSelectedGame() {

        return table.getSelectionModel()
                .getSelectedItem();
    }

    private void updateActionButtons() {

        PlayGame selected = getSelectedGame();

        boolean hasSelection = selected != null;

        boolean active =
                hasSelection && selected.active();

        detailsButton.setDisable(
                busy || !hasSelection
        );

        quantityButton.setDisable(
                busy || !active
        );

        notesButton.setDisable(
                busy || !active
        );

        archiveButton.setDisable(
                busy || !active
        );

        activateButton.setDisable(
                busy || !hasSelection || active
        );
    }

    private void initializeData() {

        setBusy(true);

        AsyncExecutor.execute(

                catalogService::getCategories,

                categories -> {

                    categoryFilter.getItems()
                            .setAll(categories);

                    setBusy(false);

                    loadData();
                },

                this::showError
        );
    }

    private void loadData() {

        if (busy) {
            return;
        }

        String search = searchField.getText();

        Category category =
                categoryFilter.getValue();

        Integer categoryId =
                category == null
                        ? null
                        : category.id();

        boolean onlyAvailable =
                availableOnly.isSelected();

        boolean onlyActive =
                activeOnly.isSelected();

        setBusy(true);

        AsyncExecutor.execute(

                () -> new LibrarySnapshot(

                        service.getPlayGames(
                                search,
                                categoryId,
                                onlyAvailable,
                                onlyActive
                        ),

                        service.getStatistics()
                ),

                result -> {

                    table.getItems().setAll(
                            result.games()
                    );

                    updateMetrics(
                            result.statistics()
                    );

                    setBusy(false);

                    statusLabel.setText(
                            "Найдено игр: "
                            + result.games().size()
                    );
                },

                this::showError
        );
    }

    private void updateMetrics(
            PlayLibraryStatistics statistics
    ) {

        gamesMetric.setValue(
                String.valueOf(
                        statistics.gamesCount()
                )
        );

        totalMetric.setValue(
                String.valueOf(
                        statistics.totalQuantity()
                )
        );

        availableMetric.setValue(
                String.valueOf(
                        statistics.availableQuantity()
                )
        );

        unavailableMetric.setValue(
                String.valueOf(
                        statistics.unavailableQuantity()
                )
        );

        double percent =
                statistics.availabilityPercent() == null
                        ? 0
                        : statistics.availabilityPercent()
                                .doubleValue();

        availabilityBar.setProgress(
                Math.max(
                        0,
                        Math.min(1, percent / 100)
                )
        );

        availabilityLabel.setText(
                String.format(
                        java.util.Locale.forLanguageTag("ru-RU"),
                        "%.2f%%",
                        percent
                )
        );
    }

    private void openAddDialog() {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                service::getAvailableGames,

                games -> {

                    setBusy(false);

                    PlayGameDialog dialog =
                            new PlayGameDialog(games);

                    dialog.showAndWait()
                            .ifPresent(
                                    request ->
                                            addGame(request)
                            );
                },

                this::showError
        );
    }

    private void addGame(
            PlayGameDialog.CreateRequest request
    ) {

        executeMutation(

                () -> service.addPlayGame(
                        request.gameId(),
                        request.quantity(),
                        request.unavailableQuantity(),
                        request.notes()
                ),

                "Игра успешно добавлена в игротеку."
        );
    }

    private void openQuantityDialog(PlayGame game) {

        if (busy || !game.active()) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getPlayGame(game.id()),

                result -> {

                    setBusy(false);

                    if (!result.active()) {

                        AlertUtils.warning(
                                "Игротека",
                                "Запись находится в архиве."
                        );

                        loadData();

                        return;
                    }

                    PlayGameQuantityDialog dialog =
                            new PlayGameQuantityDialog(result);

                    dialog.showAndWait()
                            .ifPresent(
                                    request ->
                                            changeQuantity(
                                                    result,
                                                    request
                                            )
                            );
                },

                this::showError
        );
    }

    private void changeQuantity(
            PlayGame game,
            PlayGameQuantityDialog.QuantityRequest request
    ) {

        executeMutation(

                () -> {

                    int id = game.id();

                    int amount = request.amount();

                    switch (request.operation()) {

                        case INCREASE ->
                                service.increaseQuantity(
                                        id,
                                        amount
                                );

                        case DECREASE_AVAILABLE ->
                                service.decreaseQuantity(
                                        id,
                                        amount,
                                        false
                                );

                        case DECREASE_UNAVAILABLE ->
                                service.decreaseQuantity(
                                        id,
                                        amount,
                                        true
                                );

                        case MAKE_UNAVAILABLE ->
                                service.makeUnavailable(
                                        id,
                                        amount
                                );

                        case RESTORE ->
                                service.restoreQuantity(
                                        id,
                                        amount
                                );
                    }
                },

                "Количество экземпляров обновлено."
        );
    }

    private void openNotesDialog(PlayGame game) {

        if (busy || !game.active()) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getPlayGame(game.id()),

                result -> {

                    setBusy(false);

                    if (!result.active()) {

                        AlertUtils.warning(
                                "Игротека",
                                "Запись находится в архиве."
                        );

                        loadData();

                        return;
                    }

                    PlayGameNotesDialog dialog =
                            new PlayGameNotesDialog(result);

                    dialog.showAndWait()
                            .ifPresent(
                                    notes -> executeMutation(

                                            () -> service.updateNotes(
                                                    result.id(),
                                                    notes
                                            ),

                                            "Примечание сохранено."
                                    )
                            );
                },

                this::showError
        );
    }

    private void archiveGame(PlayGame game) {

        if (busy || !game.active()) {
            return;
        }

        boolean confirmed = AlertUtils.confirm(

                "Архивирование игры",

                "Переместить игру «"
                + game.title()
                + "» в архив?\n\n"
                + "Запись и количество экземпляров "
                + "будут сохранены."
        );

        if (!confirmed) {
            return;
        }

        executeMutation(

                () -> service.deactivatePlayGame(
                        game.id()
                ),

                "Игра перемещена в архив."
        );
    }

    private void activateGame(PlayGame game) {

        if (busy || game.active()) {
            return;
        }

        boolean confirmed = AlertUtils.confirm(

                "Восстановление игры",

                "Восстановить игру «"
                + game.title()
                + "» из архива?"
        );

        if (!confirmed) {
            return;
        }

        executeMutation(

                () -> service.activatePlayGame(
                        game.id()
                ),

                "Запись игротеки восстановлена."
        );
    }

    private void showDetails(PlayGame game) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getPlayGame(game.id()),

                result -> {

                    setBusy(false);

                    Alert alert = new Alert(
                            Alert.AlertType.INFORMATION
                    );

                    alert.setTitle(
                            "Информация об игре"
                    );

                    alert.setHeaderText(
                            result.title()
                    );

                    alert.setContentText(

                            "Категория: "
                            + result.category()

                            + "\nКоличество игроков: "
                            + result.getPlayersRange()

                            + "\nВозраст: "
                            + result.getAgeLabel()

                            + "\nПродолжительность: "
                            + result.getDurationLabel()

                            + "\n\nВсего экземпляров: "
                            + result.quantity()

                            + "\nДоступно: "
                            + result.availableQuantity()

                            + "\nНедоступно: "
                            + result.unavailableQuantity()

                            + "\n\nСтатус: "
                            + result.getStatusLabel()

                            + "\n\nПримечание:\n"
                            + result.getNotesLabel()
                    );

                    alert.getDialogPane()
                            .setPrefWidth(480);

                    alert.showAndWait();
                },

                this::showError
        );
    }

    private void executeMutation(
            Runnable operation,
            String successMessage
    ) {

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

                    AlertUtils.info(
                            "Игротека",
                            successMessage
                    );

                    loadData();
                },

                this::showError
        );
    }

    private void setBusy(boolean value) {

        busy = value;

        content.setDisable(value);

        statusLabel.setText(
                value
                        ? "Загрузка данных..."
                        : ""
        );

        updateActionButtons();
    }

    private void showError(Throwable error) {

        setBusy(false);

        statusLabel.setText(
                "Не удалось выполнить операцию"
        );

        AlertUtils.error(error);
    }

    private record LibrarySnapshot(

            List<PlayGame> games,

            PlayLibraryStatistics statistics

    ) {
    }
}
