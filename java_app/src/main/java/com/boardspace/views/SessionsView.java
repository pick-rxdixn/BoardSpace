
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.components.SessionCard;
import com.boardspace.dialogs.SessionStartDialog;
import com.boardspace.dialogs.SessionFinishDialog;
import com.boardspace.models.Booking;
import com.boardspace.models.Customer;
import com.boardspace.models.GameSession;
import com.boardspace.models.GameTable;
import com.boardspace.models.SessionStatistics;
import com.boardspace.services.BookingService;
import com.boardspace.services.CustomerService;
import com.boardspace.services.SessionService;
import com.boardspace.services.TableService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

public final class SessionsView extends ScrollPane {

    private final SessionService service;

    private final CustomerService customerService;

    private final TableService tableService;

    private final BookingService bookingService;

    private final VBox content = new VBox(16);

    private final GridPane activeGrid =
            new GridPane();

    private final TableView<GameSession> historyTable =
            new TableView<>();

    private final TextField searchField =
            new TextField();

    private final ComboBox<String> statusFilter =
            new ComboBox<>();

    private final Label status =
            new Label();

    private final Label activeCountLabel =
            new Label();

    private final Button detailsButton =
            new Button("Подробнее");

    private final Button finishButton =
            new Button("Завершить сессию");

    private final MetricCard activeMetric =
            new MetricCard(
                    "Активные сессии",
                    "—",
                    "◷",
                    "Текущие посещения"
            );

    private final MetricCard guestsMetric =
            new MetricCard(
                    "Гостей в игровой зоне",
                    "—",
                    "●",
                    "На данный момент"
            );

    private final MetricCard completedMetric =
            new MetricCard(
                    "Завершённые сессии",
                    "—",
                    "✓",
                    "За всё время"
            );

    private final MetricCard revenueMetric =
            new MetricCard(
                    "Выручка игровой зоны",
                    "—",
                    "₽",
                    "За всё время"
            );

    private List<GameSession> activeSessions =
            List.of();

    private int currentColumns = 2;

    private boolean busy;

    public SessionsView(ApiClient apiClient) {

        service = new SessionService(apiClient);

        customerService =
                new CustomerService(apiClient);

        tableService =
                new TableService(apiClient);

        bookingService =
                new BookingService(apiClient);

        configurePage();

        content.getChildren().addAll(
                createHeading(),
                createMetrics(),
                createActiveSection(),
                createHistoryHeading(),
                createFilters(),
                createHistoryTable(),
                createActions(),
                status
        );

        setContent(content);

        updateActionButtons();

        loadData();
    }

    private void configurePage() {

        getStyleClass().add(
                "game-zone-scroll"
        );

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

        content.setAlignment(
                Pos.TOP_LEFT
        );

        content.setMaxWidth(
                Double.MAX_VALUE
        );

        viewportBoundsProperty().addListener(
                (obs, oldBounds, newBounds) -> {

                    double availableWidth =
                            newBounds.getWidth()

                            - content.getInsets().getLeft()

                            - content.getInsets().getRight();

                    int columns =
                            availableWidth >= 1100
                                    ? 3
                                    : availableWidth >= 600
                                            ? 2
                                            : 1;

                    if (columns != currentColumns) {

                        currentColumns = columns;

                        renderActiveSessions();
                    }
                }
        );
    }

    private HBox createHeading() {

        Label title =
                new Label("Игровые сессии");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Управление посещениями игровой зоны"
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

        Button startButton =
                new Button("+ Начать сессию");

        startButton.getStyleClass().add(
                "button-primary"
        );

        startButton.setOnAction(
                event -> openStartDialog()
        );

        HBox row = new HBox(
                12,
                heading,
                spacer,
                startButton
        );

        row.setAlignment(
                Pos.CENTER_LEFT
        );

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

            column.setHgrow(
                    Priority.ALWAYS
            );

            column.setFillWidth(true);

            grid.getColumnConstraints()
                    .add(column);
        }

        grid.add(activeMetric, 0, 0);
        grid.add(guestsMetric, 1, 0);
        grid.add(completedMetric, 0, 1);
        grid.add(revenueMetric, 1, 1);

        return grid;
    }

    private VBox createActiveSection() {

        Label title =
                new Label("Активные сессии");

        title.getStyleClass().add(
                "sessions-section-title"
        );

        activeCountLabel.getStyleClass().add(
                "session-card-caption"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button refreshButton =
                new Button("Обновить");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadData()
        );

        HBox heading = new HBox(
                10,
                title,
                activeCountLabel,
                spacer,
                refreshButton
        );

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        activeGrid.setHgap(14);
        activeGrid.setVgap(14);

        activeGrid.setMaxWidth(
                Double.MAX_VALUE
        );

        return new VBox(
                12,
                heading,
                activeGrid
        );
    }

    private void renderActiveSessions() {

        activeGrid.getChildren().stream()

                .filter(
                        node -> node instanceof SessionCard
                )

                .map(
                        node -> (SessionCard) node
                )

                .forEach(
                        SessionCard::stopTimer
                );

        activeGrid.getChildren().clear();

        activeGrid.getColumnConstraints().clear();

        activeCountLabel.setText(
                "(" + activeSessions.size() + ")"
        );

        if (activeSessions.isEmpty()) {

            Label emptyLabel = new Label(
                    "В данный момент нет активных сессий."
            );

            emptyLabel.getStyleClass().add(
                    "sessions-empty"
            );

            emptyLabel.setWrapText(true);

            emptyLabel.setMaxWidth(
                    Double.MAX_VALUE
            );

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(100);

            activeGrid.getColumnConstraints()
                    .add(column);

            activeGrid.add(
                    emptyLabel,
                    0,
                    0
            );

            return;
        }

        for (int i = 0; i < currentColumns; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(
                    100.0 / currentColumns
            );

            column.setHgrow(
                    Priority.ALWAYS
            );

            column.setFillWidth(true);

            activeGrid.getColumnConstraints()
                    .add(column);
        }

        List<GameSession> sorted =
                activeSessions.stream()

                        .sorted(
                                Comparator.comparingInt(
                                        GameSession::tableNumber
                                )
                        )

                        .toList();

        for (int i = 0; i < sorted.size(); i++) {

            GameSession session =
                    sorted.get(i);

            SessionCard card =
                    new SessionCard(

                            session,

                            () -> showSessionDetails(
                                    session
                            ),

                            () -> openFinishDialog(
                                    session
                            )
                    );

            activeGrid.add(
                    card,
                    i % currentColumns,
                    i / currentColumns
            );
        }
    }

    private VBox createHistoryHeading() {

        Label title =
                new Label("История посещений");

        title.getStyleClass().add(
                "sessions-section-title"
        );

        Label description = new Label(
                "Просмотр и поиск игровых сессий"
        );

        description.getStyleClass().add(
                "page-description"
        );

        return new VBox(
                5,
                title,
                description
        );
    }

    private FlowPane createFilters() {

        searchField.setPromptText(
                "Поиск сессии или клиента"
        );

        searchField.setPrefWidth(240);

        searchField.setOnAction(
                event -> loadData()
        );

        statusFilter.getItems().addAll(
                "Все сессии",
                "Активные",
                "Завершённые"
        );

        statusFilter.setValue(
                "Завершённые"
        );

        statusFilter.setPrefWidth(160);

        statusFilter.setOnAction(
                event -> loadData()
        );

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

                    if ("Завершённые".equals(
                            statusFilter.getValue()
                    )) {

                        loadData();

                    } else {

                        statusFilter.setValue(
                                "Завершённые"
                        );
                    }
                }
        );

        FlowPane filters =
                new FlowPane();

        filters.setHgap(10);
        filters.setVgap(10);

        filters.setAlignment(
                Pos.CENTER_LEFT
        );

        filters.getStyleClass().add(
                "filter-panel"
        );

        filters.getChildren().addAll(
                searchField,
                statusFilter,
                searchButton,
                resetButton
        );

        return filters;
    }

    private TableView<GameSession> createHistoryTable() {

        historyTable.getStyleClass().add(
                "data-table"
        );

        historyTable.setPrefHeight(340);

        historyTable.setPlaceholder(
                new Label("Игровые сессии не найдены")
        );

        historyTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        historyTable.getSelectionModel()
                .setSelectionMode(
                        SelectionMode.SINGLE
                );

        historyTable.getColumns().add(
                createColumn(
                        "№",
                        session -> String.valueOf(
                                session.id()
                        ),
                        45
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Стол",
                        session -> "№"
                                + session.tableNumber(),
                        60
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Клиент",
                        GameSession::getCustomerLabel,
                        150
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Начало",
                        GameSession::getFormattedStart,
                        125
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Окончание",
                        GameSession::getFormattedEnd,
                        125
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Гости",
                        session -> String.valueOf(
                                session.guestCount()
                        ),
                        55
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Время",
                        GameSession::getDurationLabel,
                        90
                )
        );

        historyTable.getColumns().add(
                createColumn(
                        "Стоимость",
                        GameSession::getFormattedCost,
                        105
                )
        );

        TableColumn<GameSession, String> statusColumn =
                createColumn(
                        "Статус",
                        GameSession::getStatusLabel,
                        100
                );

        statusColumn.setCellFactory(
                column -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            String item,
                            boolean empty
                    ) {

                        super.updateItem(
                                item,
                                empty
                        );

                        setText(
                                empty ? null : item
                        );

                        setStyle("");

                        if (empty || item == null) {
                            return;
                        }

                        String color =
                                "Активна".equals(item)
                                        ? "#059669"
                                        : "#64748B";

                        setStyle(
                                "-fx-text-fill: "
                                + color
                                + "; -fx-font-weight: bold;"
                        );
                    }
                }
        );

        historyTable.getColumns().add(
                statusColumn
        );

        historyTable.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateActionButtons()
                );

        historyTable.setRowFactory(
                view -> {

                    TableRow<GameSession> row =
                            new TableRow<>();

                    row.setOnMouseClicked(
                            event -> {

                                if (event.getClickCount() == 2

                                        && !row.isEmpty()

                                        && !busy) {

                                    showSessionDetails(
                                            row.getItem()
                                    );
                                }
                            }
                    );

                    return row;
                }
        );

        return historyTable;
    }

    private TableColumn<GameSession, String> createColumn(
            String title,
            Function<GameSession, String> extractor,
            double width
    ) {

        TableColumn<GameSession, String> column =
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

    private FlowPane createActions() {

        detailsButton.getStyleClass().add(
                "button-secondary"
        );

        detailsButton.setOnAction(
                event -> {

                    GameSession selected =
                            getSelectedSession();

                    if (selected != null) {

                        showSessionDetails(
                                selected
                        );
                    }
                }
        );

        finishButton.getStyleClass().add(
                "button-primary"
        );

        finishButton.setOnAction(
                event -> {

                    GameSession selected =
                            getSelectedSession();

                    if (selected != null) {

                        openFinishDialog(
                                selected
                        );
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

        FlowPane actions =
                new FlowPane();

        actions.setHgap(10);
        actions.setVgap(10);

        actions.setAlignment(
                Pos.CENTER_RIGHT
        );

        actions.getChildren().addAll(
                detailsButton,
                finishButton,
                refreshButton
        );

        return actions;
    }

    private GameSession getSelectedSession() {

        return historyTable
                .getSelectionModel()
                .getSelectedItem();
    }

    private void updateActionButtons() {

        GameSession selected =
                getSelectedSession();

        detailsButton.setDisable(
                selected == null || busy
        );

        finishButton.setDisable(

                selected == null

                || !selected.isActive()

                || busy
        );
    }

    private String getApiStatus() {

        String selected =
                statusFilter.getValue();

        if (selected == null) {
            return null;
        }

        return switch (selected) {

            case "Активные" ->
                    "active";

            case "Завершённые" ->
                    "completed";

            default -> null;
        };
    }

    private void loadData() {

        if (busy) {
            return;
        }

        String search =
                searchField.getText();

        String apiStatus =
                getApiStatus();

        setBusy(true);

        AsyncExecutor.execute(

                () -> new SessionSnapshot(

                        service.getActiveSessions(),

                        service.getSessions(
                                search,
                                apiStatus
                        ),

                        service.getStatistics()
                ),

                result -> {

                    activeSessions =
                            result.activeSessions();

                    renderActiveSessions();

                    historyTable.getItems().setAll(
                            result.history()
                    );

                    updateMetrics(
                            result.statistics()
                    );

                    setBusy(false);

                    status.setText(

                            "Активных сессий: "
                            + activeSessions.size()

                            + " | Найдено записей: "
                            + result.history().size()
                    );
                },

                this::showError
        );
    }

    private void updateMetrics(
            SessionStatistics statistics
    ) {

        activeMetric.setValue(
                String.valueOf(
                        statistics.activeSessions()
                )
        );

        guestsMetric.setValue(
                String.valueOf(
                        statistics.currentGuests()
                )
        );

        completedMetric.setValue(
                String.valueOf(
                        statistics.completedSessions()
                )
        );

        revenueMetric.setValue(
                formatMoney(
                        statistics.totalRevenue()
                )
        );
    }

    private void openStartDialog() {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> new StartDialogData(

                        tableService.getTables(),

                        customerService.getCustomers(
                                "",
                                true
                        ),

                        bookingService.getBookings(
                                "",
                                "confirmed"
                        )
                ),

                result -> {

                    setBusy(false);

                    SessionStartDialog dialog =
                            new SessionStartDialog(

                                    service,

                                    result.tables(),

                                    result.customers(),

                                    result.bookings()
                            );

                    dialog.showAndWait()
                            .ifPresent(
                                    this::startSession
                            );
                },

                this::showError
        );
    }

    private void startSession(
            SessionStartDialog.StartRequest request
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    if (request.isFromBooking()) {

                        service.startSessionFromBooking(
                                request.bookingId()
                        );

                    } else {

                        service.startSession(

                                request.tableId(),

                                request.guestCount(),

                                request.customerId()
                        );
                    }

                    return true;
                },

                result -> {

                    setBusy(false);

                    AlertUtils.info(
                            "Игровые сессии",
                            "Игровая сессия успешно начата."
                    );

                    loadData();
                },

                this::showError
        );
    }

    private void openFinishDialog(
            GameSession session
    ) {

        if (busy || !session.isActive()) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getSession(
                        session.id()
                ),

                result -> {

                    setBusy(false);

                    if (!result.isActive()) {

                        AlertUtils.warning(
                                "Игровые сессии",
                                "Сессия уже завершена."
                        );

                        loadData();

                        return;
                    }

                    SessionFinishDialog dialog =
                            new SessionFinishDialog(
                                    service,
                                    result
                            );

                    boolean confirmed =
                            dialog.showAndWait()
                                    .orElse(false);

                    if (confirmed) {

                        finishSession(result);
                    }
                },

                this::showError
        );
    }

    private void finishSession(
            GameSession session
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.finishSession(
                        session.id()
                ),

                result -> {

                    // Завершение уже подтверждено сервером.
                    // Отдельно получаем итоговые данные.

                    AsyncExecutor.execute(

                            () -> service.getSession(
                                    session.id()
                            ),

                            completed -> {

                                setBusy(false);

                                AlertUtils.info(

                                        "Сессия завершена",

                                        "Игровой стол №"
                                        + completed.tableNumber()

                                        + "\n\nПродолжительность: "
                                        + completed.getDurationLabel()

                                        + "\nИтоговая стоимость: "
                                        + formatMoney(
                                                completed.total()
                                        )
                                );

                                loadData();
                            },

                            error -> {

                                setBusy(false);

                                AlertUtils.warning(
                                        "Сессия завершена",
                                        "Сервер подтвердил завершение, "
                                        + "но итоговые данные "
                                        + "получить не удалось. "
                                        + "Обновите страницу."
                                );

                                loadData();
                            }
                    );
                },

                this::showError
        );
    }

    private void showSessionDetails(
            GameSession session
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getSession(
                        session.id()
                ),

                result -> {

                    setBusy(false);

                    Alert alert = new Alert(
                            Alert.AlertType.INFORMATION
                    );

                    alert.setTitle(
                            "Игровая сессия"
                    );

                    alert.setHeaderText(
                            "Сессия №"
                            + result.id()
                    );

                    alert.setContentText(

                            "Игровой стол: №"
                            + result.tableNumber()

                            + "\nКлиент: "
                            + result.getCustomerLabel()

                            + "\nКоличество гостей: "
                            + result.guestCount()

                            + "\nТип посещения: "
                            + result.getSourceLabel()

                            + "\n\nНачало: "
                            + result.getFormattedStart()

                            + "\nОкончание: "
                            + result.getFormattedEnd()

                            + "\nПродолжительность: "
                            + result.getDurationLabel()

                            + "\n\nТариф: "
                            + formatMoney(
                                    result.hourlyRate()
                            )
                            + " / час"

                            + "\n"
                            + (result.isActive()
                                    ? "Текущая стоимость: "
                                    : "Итоговая стоимость: ")

                            + (result.isActive()
                                    ? formatMoney(
                                            result.currentCost()
                                    )
                                    : formatMoney(
                                            result.total()
                                    ))

                            + "\n\nСтатус: "
                            + result.getStatusLabel()
                    );

                    alert.getDialogPane()
                            .setPrefWidth(480);

                    alert.showAndWait();
                },

                this::showError
        );
    }

    private String formatMoney(
            BigDecimal value
    ) {

        if (value == null) {
            return "—";
        }

        return value.setScale(
                        2,
                        RoundingMode.HALF_UP
                )

                .toPlainString()

                .replace(".", ",")

                + " ₽";
    }

    private void setBusy(boolean value) {

        busy = value;

        content.setDisable(value);

        status.setText(
                value
                        ? "Загрузка данных..."
                        : ""
        );

        updateActionButtons();
    }

    private void showError(Throwable error) {

        setBusy(false);

        status.setText(
                "Не удалось выполнить операцию"
        );

        AlertUtils.error(error);
    }

    private record SessionSnapshot(

            List<GameSession> activeSessions,

            List<GameSession> history,

            SessionStatistics statistics

    ) {
    }

    private record StartDialogData(

            List<GameTable> tables,

            List<Customer> customers,

            List<Booking> bookings

    ) {
    }
}
