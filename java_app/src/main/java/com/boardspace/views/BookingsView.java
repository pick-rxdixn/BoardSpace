
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.BookingDialog;
import com.boardspace.models.Booking;
import com.boardspace.models.BookingStatistics;
import com.boardspace.models.Customer;
import com.boardspace.models.GameTable;
import com.boardspace.services.BookingService;
import com.boardspace.services.CustomerService;
import com.boardspace.services.TableService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class BookingsView extends ScrollPane {

    private final BookingService service;

    private final CustomerService customerService;

    private final TableService tableService;

    private final VBox content = new VBox(16);

    private final TableView<Booking> table =
            new TableView<>();

    private final TextField searchField =
            new TextField();

    private final ComboBox<String> statusFilter =
            new ComboBox<>();

    private final Label status =
            new Label();

    private final Button editButton =
            new Button("Редактировать");

    private final Button cancelButton =
            new Button("Отменить бронирование");

    private final MetricCard totalMetric =
            new MetricCard(
                    "Всего бронирований",
                    "—",
                    "▧",
                    "За всё время"
            );

    private final MetricCard upcomingMetric =
            new MetricCard(
                    "Предстоящие",
                    "—",
                    "◷",
                    "Запланированные посещения"
            );

    private final MetricCard currentMetric =
            new MetricCard(
                    "Текущие",
                    "—",
                    "●",
                    "На данный момент"
            );

    private final MetricCard expiredMetric =
            new MetricCard(
                    "Просроченные",
                    "—",
                    "!",
                    "Требуют внимания"
            );

    private boolean busy;

    public BookingsView(ApiClient apiClient) {

        service = new BookingService(apiClient);

        customerService =
                new CustomerService(apiClient);

        tableService =
                new TableService(apiClient);

        configurePage();

        content.getChildren().addAll(
                createHeading(),
                createMetrics(),
                createFilters(),
                createTable(),
                createActions(),
                status
        );

        setContent(content);

        updateActionButtons();

        loadBookings();
    }

    private void configurePage() {

        getStyleClass().add(
                "game-zone-scroll"
        );

        setFitToWidth(true);
        setFitToHeight(false);
        setPannable(true);

        setMinHeight(0);
        setMinWidth(0);

        setMaxHeight(Double.MAX_VALUE);
        setMaxWidth(Double.MAX_VALUE);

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
    }

    private HBox createHeading() {

        Label title =
                new Label("Бронирования");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Управление посещениями игровой зоны"
        );

        description.getStyleClass().add(
                "page-description"
        );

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
                new Button("+ Создать бронирование");

        addButton.getStyleClass().add(
                "button-primary"
        );

        addButton.setOnAction(
                event -> openBookingDialog(null)
        );

        HBox row = new HBox(
                12,
                heading,
                spacer,
                addButton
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

        grid.add(totalMetric, 0, 0);
        grid.add(upcomingMetric, 1, 0);
        grid.add(currentMetric, 0, 1);
        grid.add(expiredMetric, 1, 1);

        return grid;
    }

    private FlowPane createFilters() {

        searchField.setPromptText(
                "Имя или телефон клиента"
        );

        searchField.setPrefWidth(230);

        searchField.setOnAction(
                event -> loadBookings()
        );

        statusFilter.getItems().addAll(
                "Все статусы",
                "Подтверждённые",
                "Предстоящие",
                "Текущие",
                "Просроченные",
                "Завершённые",
                "Отменённые"
        );

        statusFilter.setValue(
                "Все статусы"
        );

        statusFilter.setPrefWidth(170);

        statusFilter.setOnAction(
                event -> loadBookings()
        );

        Button searchButton =
                new Button("Найти");

        searchButton.getStyleClass().add(
                "button-primary"
        );

        searchButton.setOnAction(
                event -> loadBookings()
        );

        Button resetButton =
                new Button("Сбросить");

        resetButton.getStyleClass().add(
                "button-secondary"
        );

        resetButton.setOnAction(
                event -> {

                    searchField.clear();

                    if ("Все статусы".equals(
                            statusFilter.getValue()
                    )) {

                        loadBookings();

                    } else {

                        statusFilter.setValue(
                                "Все статусы"
                        );
                    }
                }
        );

        FlowPane filters = new FlowPane();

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

    private TableView<Booking> createTable() {

        table.getStyleClass().add(
                "data-table"
        );

        table.setPlaceholder(
                new Label("Бронирования не найдены")
        );

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPrefHeight(360);

        table.getSelectionModel()
                .setSelectionMode(
                        SelectionMode.SINGLE
                );

        table.getColumns().add(
                createColumn(
                        "№",
                        booking -> String.valueOf(
                                booking.id()
                        ),
                        45
                )
        );

        table.getColumns().add(
                createColumn(
                        "Клиент",
                        Booking::customerName,
                        150
                )
        );

        table.getColumns().add(
                createColumn(
                        "Стол",
                        booking -> "№"
                                + booking.tableNumber(),
                        60
                )
        );

        table.getColumns().add(
                createColumn(
                        "Начало",
                        Booking::getFormattedStart,
                        125
                )
        );

        table.getColumns().add(
                createColumn(
                        "Окончание",
                        Booking::getFormattedEnd,
                        125
                )
        );

        table.getColumns().add(
                createColumn(
                        "Гости",
                        booking -> String.valueOf(
                                booking.guestCount()
                        ),
                        55
                )
        );

        table.getColumns().add(
                createColumn(
                        "Стоимость",
                        booking -> formatMoney(
                                booking.estimatedCost()
                        ),
                        100
                )
        );

        TableColumn<Booking, String> statusColumn =
                createColumn(
                        "Статус",
                        Booking::getStatusLabel,
                        115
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

                        String color = switch (item) {

                            case "Предстоящее",
                                 "Подтверждено" ->
                                    "#2563EB";

                            case "Текущее",
                                 "Завершено" ->
                                    "#059669";

                            case "Просрочено" ->
                                    "#D97706";

                            case "Отменено" ->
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

        table.getColumns().add(
                statusColumn
        );

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateActionButtons()
                );

        table.setRowFactory(
                view -> {

                    TableRow<Booking> row =
                            new TableRow<>();

                    row.setOnMouseClicked(
                            event -> {

                                if (event.getClickCount() == 2
                                        && !row.isEmpty()
                                        && !busy) {

                                    Booking booking =
                                            row.getItem();

                                    if (booking.isConfirmed()) {

                                        openBookingDialog(
                                                booking
                                        );

                                    } else {

                                        showBookingDetails(
                                                booking
                                        );
                                    }
                                }
                            }
                    );

                    return row;
                }
        );

        return table;
    }

    private TableColumn<Booking, String> createColumn(
            String title,
            Function<Booking, String> extractor,
            double width
    ) {

        TableColumn<Booking, String> column =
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

        Button detailsButton =
                new Button("Подробнее");

        detailsButton.getStyleClass().add(
                "button-secondary"
        );

        detailsButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull()
        );

        detailsButton.setOnAction(
                event -> {

                    Booking selected =
                            getSelectedBooking();

                    if (selected != null) {

                        showBookingDetails(
                                selected
                        );
                    }
                }
        );

        editButton.getStyleClass().add(
                "button-secondary"
        );

        editButton.setOnAction(
                event -> {

                    Booking selected =
                            getSelectedBooking();

                    if (selected != null) {

                        openBookingDialog(
                                selected
                        );
                    }
                }
        );

        cancelButton.getStyleClass().add(
                "button-secondary"
        );

        cancelButton.setStyle(
                "-fx-text-fill: #DC2626;"
        );

        cancelButton.setOnAction(
                event -> cancelSelectedBooking()
        );

        Button refreshButton =
                new Button("Обновить");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadBookings()
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(10);
        actions.setVgap(10);

        actions.setAlignment(
                Pos.CENTER_RIGHT
        );

        actions.getChildren().addAll(
                detailsButton,
                editButton,
                cancelButton,
                refreshButton
        );

        return actions;
    }

    private Booking getSelectedBooking() {

        return table.getSelectionModel()
                .getSelectedItem();
    }

    private void updateActionButtons() {

        Booking selected =
                getSelectedBooking();

        boolean editable =
                selected != null
                        && selected.isConfirmed()
                        && !busy;

        editButton.setDisable(
                !editable
        );

        cancelButton.setDisable(
                !editable
        );
    }

    private String getApiStatus(
            String selected
    ) {

        return switch (selected) {

            case "Подтверждённые",
                 "Предстоящие",
                 "Текущие",
                 "Просроченные" ->
                    "confirmed";

            case "Завершённые" ->
                    "completed";

            case "Отменённые" ->
                    "cancelled";

            default -> null;
        };
    }

    private List<Booking> filterComputedStatuses(
            List<Booking> bookings,
            String selected
    ) {

        return switch (selected) {

            case "Предстоящие" ->
                    bookings.stream()
                            .filter(
                                    Booking::isUpcoming
                            )
                            .toList();

            case "Текущие" ->
                    bookings.stream()
                            .filter(
                                    Booking::isCurrent
                            )
                            .toList();

            case "Просроченные" ->
                    bookings.stream()
                            .filter(
                                    Booking::isExpired
                            )
                            .toList();

            default -> bookings;
        };
    }

    private void loadBookings() {

        if (busy) {
            return;
        }

        String search =
                searchField.getText();

        String selected =
                statusFilter.getValue() == null
                        ? "Все статусы"
                        : statusFilter.getValue();

        String apiStatus =
                getApiStatus(selected);

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    List<Booking> bookings =
                            service.getBookings(
                                    search,
                                    apiStatus
                            );

                    BookingStatistics statistics =
                            service.getStatistics();

                    return new BookingSnapshot(
                            filterComputedStatuses(
                                    bookings,
                                    selected
                            ),
                            statistics
                    );
                },

                result -> {

                    table.getItems().setAll(
                            result.bookings()
                    );

                    updateMetrics(
                            result.statistics()
                    );

                    setBusy(false);

                    status.setText(
                            "Найдено бронирований: "
                            + result.bookings().size()
                    );
                },

                this::showError
        );
    }

    private void updateMetrics(
            BookingStatistics statistics
    ) {

        totalMetric.setValue(
                String.valueOf(
                        statistics.totalBookings()
                )
        );

        upcomingMetric.setValue(
                String.valueOf(
                        statistics.upcomingBookings()
                )
        );

        currentMetric.setValue(
                String.valueOf(
                        statistics.currentBookings()
                )
        );

        expiredMetric.setValue(
                String.valueOf(
                        statistics.expiredBookings()
                )
        );
    }

    private void openBookingDialog(
            Booking booking
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> new DialogData(

                        customerService.getCustomers(
                                "",
                                false
                        ),

                        tableService.getTables(),

                        booking == null
                                ? null
                                : service.getBooking(
                                        booking.id()
                                )
                ),

                result -> {

                    setBusy(false);

                    BookingDialog dialog =
                            new BookingDialog(
                                    service,
                                    result.customers(),
                                    result.tables(),
                                    result.booking()
                            );

                    dialog.showAndWait()
                            .ifPresent(
                                    data -> saveBooking(
                                            result.booking(),
                                            data
                                    )
                            );
                },

                this::showError
        );
    }

    private void saveBooking(
            Booking booking,
            Map<String, Object> data
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    if (booking == null) {

                        service.addBooking(
                                data
                        );

                    } else {

                        service.updateBooking(
                                booking.id(),
                                data
                        );
                    }

                    return true;
                },

                result -> {

                    setBusy(false);

                    AlertUtils.info(
                            "Бронирования",
                            booking == null
                                    ? "Бронирование создано."
                                    : "Бронирование обновлено."
                    );

                    loadBookings();
                },

                this::showError
        );
    }

    private void cancelSelectedBooking() {

        Booking selected =
                getSelectedBooking();

        if (selected == null
                || !selected.isConfirmed()
                || busy) {

            return;
        }

        boolean confirmed =
                AlertUtils.confirm(
                        "Отмена бронирования",
                        "Отменить бронирование №"
                        + selected.id()
                        + "?\n\nКлиент: "
                        + selected.customerName()
                        + "\nСтол №"
                        + selected.tableNumber()
                        + "\nНачало: "
                        + selected.getFormattedStart()
                );

        if (!confirmed) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    service.cancelBooking(
                            selected.id()
                    );

                    return true;
                },

                result -> {

                    setBusy(false);

                    AlertUtils.info(
                            "Бронирования",
                            "Бронирование отменено."
                    );

                    loadBookings();
                },

                this::showError
        );
    }

    private void showBookingDetails(
            Booking booking
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getBooking(
                        booking.id()
                ),

                result -> {

                    setBusy(false);

                    Alert alert = new Alert(
                            Alert.AlertType.INFORMATION
                    );

                    alert.setTitle(
                            "Бронирование"
                    );

                    alert.setHeaderText(
                            "Бронирование №"
                            + result.id()
                    );

                    alert.setContentText(
                            "Клиент: "
                            + result.customerName()

                            + "\nТелефон: "
                            + result.customerPhone()

                            + "\n\nИгровой стол: №"
                            + result.tableNumber()

                            + "\nВместимость: "
                            + result.capacity()
                            + " чел."

                            + "\nКоличество гостей: "
                            + result.guestCount()

                            + "\n\nНачало: "
                            + result.getFormattedStart()

                            + "\nОкончание: "
                            + result.getFormattedEnd()

                            + "\n\nТариф: "
                            + formatMoney(
                                    result.hourlyRate()
                            )
                            + " / час"

                            + "\nСтоимость: "
                            + formatMoney(
                                    result.estimatedCost()
                            )

                            + "\nСтатус: "
                            + result.getStatusLabel()

                            + "\n\nПримечание: "
                            + result.getNotesLabel()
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

    private record BookingSnapshot(
            List<Booking> bookings,
            BookingStatistics statistics
    ) {
    }

    private record DialogData(
            List<Customer> customers,
            List<GameTable> tables,
            Booking booking
    ) {
    }
}
