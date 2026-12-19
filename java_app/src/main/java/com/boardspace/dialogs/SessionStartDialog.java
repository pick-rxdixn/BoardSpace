
package com.boardspace.dialogs;

import com.boardspace.models.Booking;
import com.boardspace.models.Customer;
import com.boardspace.models.GameTable;
import com.boardspace.services.SessionService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class SessionStartDialog
        extends Dialog<SessionStartDialog.StartRequest> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm"
            );

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    private final SessionService service;

    private final List<GameTable> tables;

    private final RadioButton walkInRadio =
            new RadioButton("Без бронирования");

    private final RadioButton bookingRadio =
            new RadioButton("По бронированию");

    private final ComboBox<GameTable> tableBox =
            new ComboBox<>();

    private final ComboBox<Customer> customerBox =
            new ComboBox<>();

    private final ComboBox<Booking> bookingBox =
            new ComboBox<>();

    private final Spinner<Integer> guestCount =
            new Spinner<>(1, 100, 1);

    private final Label tableInfo =
            new Label("—");

    private final Label rateLabel =
            new Label("—");

    private final Label bookingInfo =
            new Label();

    private final Label nextBookingLabel =
            new Label();

    private final VBox walkInPanel =
            new VBox(14);

    private final VBox bookingPanel =
            new VBox(14);

    private final ButtonType startButtonType =
            new ButtonType(
                    "Начать сессию",
                    ButtonBar.ButtonData.OK_DONE
            );

    private StartRequest resultData;

    private long availabilityRequestId;

    public SessionStartDialog(
            SessionService service,
            List<GameTable> tables,
            List<Customer> customers,
            List<Booking> bookings
    ) {

        this.service = service;
        this.tables = List.copyOf(tables);

        setTitle("Начало игровой сессии");

        setHeaderText(
                "Оформление посещения игровой зоны"
        );

        setResizable(true);

        getDialogPane().setPrefWidth(620);
        getDialogPane().setPrefHeight(560);

        getDialogPane().getButtonTypes().addAll(
                startButtonType,
                ButtonType.CANCEL
        );

        configureFields(
                customers,
                bookings
        );

        getDialogPane().setContent(
                createContent()
        );

        configureListeners();

        updateMode();

        Node startButton = getDialogPane()
                .lookupButton(startButtonType);

        startButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    try {

                        resultData = buildRequest();

                    } catch (Exception error) {

                        event.consume();

                        AlertUtils.warning(
                                "Проверьте данные",
                                error.getMessage()
                        );
                    }
                }
        );

        setResultConverter(
                button -> button == startButtonType
                        ? resultData
                        : null
        );
    }

    private void configureFields(
            List<Customer> customers,
            List<Booking> bookings
    ) {

        ToggleGroup modeGroup =
                new ToggleGroup();

        walkInRadio.setToggleGroup(
                modeGroup
        );

        bookingRadio.setToggleGroup(
                modeGroup
        );

        walkInRadio.setSelected(true);

        tableBox.getItems().setAll(
                tables.stream()

                        .filter(
                                GameTable::isAvailable
                        )

                        .toList()
        );

        customerBox.getItems().setAll(
                customers.stream()

                        .filter(
                                Customer::active
                        )

                        .toList()
        );

        bookingBox.getItems().setAll(
                bookings.stream()

                        .filter(
                                Booking::isCurrent
                        )

                        .filter(booking ->
                                tables.stream()
                                        .anyMatch(table ->
                                                table.id()
                                                        == booking.tableId()

                                                && table.active()

                                                && !"occupied".equals(
                                                        table.status()
                                                )

                                                && !"unavailable".equals(
                                                        table.status()
                                                )
                                        )
                        )

                        .toList()
        );

        tableBox.setPromptText(
                "Выберите свободный стол"
        );

        customerBox.setPromptText(
                "Без регистрации"
        );

        bookingBox.setPromptText(
                "Выберите текущее бронирование"
        );

        tableBox.setMaxWidth(
                Double.MAX_VALUE
        );

        customerBox.setMaxWidth(
                Double.MAX_VALUE
        );

        bookingBox.setMaxWidth(
                Double.MAX_VALUE
        );

        guestCount.setEditable(false);

        guestCount.setMaxWidth(
                Double.MAX_VALUE
        );

        bookingBox.setCellFactory(
                list -> createBookingCell()
        );

        bookingBox.setButtonCell(
                createBookingCell()
        );

        bookingInfo.setWrapText(true);

        bookingInfo.setStyle(
                "-fx-text-fill: #334155;"
        );

        nextBookingLabel.setWrapText(true);

        nextBookingLabel.setMaxWidth(
                Double.MAX_VALUE
        );

        nextBookingLabel.setVisible(false);

        nextBookingLabel.setManaged(false);

        rateLabel.setStyle(
                "-fx-font-size: 24px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );
    }

    private ListCell<Booking> createBookingCell() {

        return new ListCell<>() {

            @Override
            protected void updateItem(
                    Booking booking,
                    boolean empty
            ) {

                super.updateItem(
                        booking,
                        empty
                );

                if (empty || booking == null) {

                    setText(null);

                    return;
                }

                setText(
                        "№" + booking.id()

                        + " | Стол №"
                        + booking.tableNumber()

                        + " | "
                        + booking.customerName()

                        + " | "
                        + booking.getFormattedStart()
                );
            }
        };
    }

    private ScrollPane createContent() {

        HBox modeRow = new HBox(
                24,
                walkInRadio,
                bookingRadio
        );

        modeRow.setAlignment(
                Pos.CENTER_LEFT
        );

        modeRow.setPadding(
                new Insets(14)
        );

        modeRow.setStyle(
                "-fx-background-color: #F1F5F9;"
                + "-fx-background-radius: 8px;"
        );

        createWalkInPanel();

        createBookingPanel();

        Label rateTitle = new Label(
                "Стоимость одного часа"
        );

        rateTitle.setStyle(
                "-fx-text-fill: #475569;"
        );

        Label rateDescription = new Label(
                "Итоговая сумма рассчитывается "
                + "при завершении посещения."
        );

        rateDescription.setWrapText(true);

        rateDescription.setStyle(
                "-fx-text-fill: #64748B;"
        );

        VBox ratePanel = new VBox(
                6,
                rateTitle,
                rateLabel,
                rateDescription
        );

        ratePanel.setPadding(
                new Insets(16)
        );

        ratePanel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-color: #A7F3D0;"
                + "-fx-border-radius: 10px;"
        );

        VBox content = new VBox(
                16,
                new Label("Способ начала посещения"),
                modeRow,
                walkInPanel,
                bookingPanel,
                ratePanel
        );

        content.setPadding(
                new Insets(16)
        );

        ScrollPane scrollPane =
                new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background-color: transparent;"
        );

        return scrollPane;
    }

    private void createWalkInPanel() {

        Button clearCustomerButton =
                new Button("Очистить");

        clearCustomerButton.getStyleClass().add(
                "button-secondary"
        );

        clearCustomerButton.setOnAction(
                event -> customerBox
                        .getSelectionModel()
                        .clearSelection()
        );

        HBox customerRow = new HBox(
                8,
                customerBox,
                clearCustomerButton
        );

        HBox.setHgrow(
                customerBox,
                Priority.ALWAYS
        );

        Label customerDescription =
                new Label(
                        "Выбор клиента необязателен."
                );

        customerDescription.setStyle(
                "-fx-text-fill: #64748B;"
        );

        walkInPanel.getChildren().addAll(

                createField(
                        "Игровой стол *",
                        tableBox
                ),

                tableInfo,

                createField(
                        "Количество гостей *",
                        guestCount
                ),

                createField(
                        "Клиент",
                        customerRow
                ),

                customerDescription,

                nextBookingLabel
        );

        tableInfo.setStyle(
                "-fx-text-fill: #64748B;"
        );
    }

    private void createBookingPanel() {

        Label description = new Label(
                "Доступны подтверждённые бронирования, "
                + "время которых уже наступило "
                + "и ещё не закончилось."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #64748B;"
        );

        bookingInfo.setPadding(
                new Insets(14)
        );

        bookingInfo.setMaxWidth(
                Double.MAX_VALUE
        );

        bookingInfo.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 8px;"
                + "-fx-text-fill: #334155;"
        );

        bookingPanel.getChildren().addAll(

                createField(
                        "Бронирование *",
                        bookingBox
                ),

                description,

                bookingInfo
        );
    }

    private VBox createField(
            String title,
            Node field
    ) {

        Label label = new Label(title);

        label.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        return new VBox(
                6,
                label,
                field
        );
    }

    private void configureListeners() {

        walkInRadio.selectedProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateMode()
                );

        tableBox.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateTableInformation()
                );

        bookingBox.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateBookingInformation()
                );
    }

    private void updateMode() {

        boolean walkIn =
                walkInRadio.isSelected();

        walkInPanel.setVisible(walkIn);

        walkInPanel.setManaged(walkIn);

        bookingPanel.setVisible(!walkIn);

        bookingPanel.setManaged(!walkIn);

        if (walkIn) {

            updateTableInformation();

        } else {

            availabilityRequestId++;

            updateBookingInformation();
        }
    }

    private void updateTableInformation() {

        GameTable table =
                tableBox.getValue();

        if (table == null) {

            tableInfo.setText(
                    "Выберите свободный игровой стол."
            );

            rateLabel.setText("—");

            availabilityRequestId++;

            hideNextBooking();

            return;
        }

        tableInfo.setText(
                "Вместимость: "
                + table.capacity()
                + " чел."
        );

        int currentGuests =
                guestCount.getValue();

        guestCount.setValueFactory(
                new SpinnerValueFactory
                        .IntegerSpinnerValueFactory(
                                1,
                                table.capacity(),
                                Math.min(
                                        currentGuests,
                                        table.capacity()
                                )
                        )
        );

        rateLabel.setText(
                formatMoney(
                        table.hourlyRate()
                ) + " / час"
        );

        loadNextBooking(table);
    }

    private void updateBookingInformation() {

        Booking booking =
                bookingBox.getValue();

        if (booking == null) {

            bookingInfo.setText(

                    bookingBox.getItems().isEmpty()

                            ? "Нет доступных текущих "
                                    + "бронирований."

                            : "Выберите бронирование "
                                    + "для просмотра информации."
            );

            rateLabel.setText("—");

            return;
        }

        bookingInfo.setText(

                "Клиент: "
                + booking.customerName()

                + "\nИгровой стол: №"
                + booking.tableNumber()

                + "\nКоличество гостей: "
                + booking.guestCount()

                + "\n\nНачало: "
                + booking.getFormattedStart()

                + "\nОкончание: "
                + booking.getFormattedEnd()
        );

        BigDecimal rate = tables.stream()

                .filter(table ->
                        table.id()
                                == booking.tableId()
                )

                .map(
                        GameTable::hourlyRate
                )

                .findFirst()

                .orElse(
                        booking.hourlyRate()
                );

        rateLabel.setText(
                formatMoney(rate)
                        + " / час"
        );
    }

    private void loadNextBooking(
            GameTable table
    ) {

        long requestId =
                ++availabilityRequestId;

        showNextBooking(
                "Проверка ближайших бронирований...",
                false
        );

        AsyncExecutor.execute(

                () -> service.getNextBooking(
                        table.id()
                ),

                data -> {

                    if (!isCurrentRequest(
                            requestId,
                            table
                    )) {

                        return;
                    }

                    if (data == null
                            || data.isNull()
                            || data.isMissingNode()
                            || data.path("start_at")
                                    .asText()
                                    .isBlank()) {

                        showNextBooking(
                                "Ближайших бронирований нет.",
                                false
                        );

                        return;
                    }

                    String start =
                            formatDateTime(
                                    data.path("start_at")
                                            .asText()
                            );

                    String end =
                            formatDateTime(
                                    data.path("end_at")
                                            .asText()
                            );

                    String customer =
                            data.path("customer_name")
                                    .asText("—");

                    int guests =
                            data.path("guest_count")
                                    .asInt();

                    showNextBooking(

                            "Внимание! Стол забронирован."

                            + "\nНачало: "
                            + start

                            + "\nОкончание: "
                            + end

                            + "\nКлиент: "
                            + customer

                            + "\nКоличество гостей: "
                            + guests

                            + "\n\nУчитывайте это время "
                            + "при обслуживании посетителей.",

                            true
                    );
                },

                error -> {

                    if (!isCurrentRequest(
                            requestId,
                            table
                    )) {

                        return;
                    }

                    showNextBooking(

                            "Не удалось проверить ближайшее "
                            + "бронирование. Доступность "
                            + "будет проверена сервером "
                            + "при начале сессии.",

                            true
                    );
                }
        );
    }

    private boolean isCurrentRequest(
            long requestId,
            GameTable table
    ) {

        return requestId
                        == availabilityRequestId

                && walkInRadio.isSelected()

                && table.equals(
                        tableBox.getValue()
                );
    }

    private void showNextBooking(
            String message,
            boolean warning
    ) {

        nextBookingLabel.setText(
                message
        );

        nextBookingLabel.setVisible(true);

        nextBookingLabel.setManaged(true);

        nextBookingLabel.setPadding(
                new Insets(12)
        );

        if (warning) {

            nextBookingLabel.setStyle(
                    "-fx-background-color: #FFFBEB;"
                    + "-fx-background-radius: 8px;"
                    + "-fx-border-color: #FDE68A;"
                    + "-fx-border-radius: 8px;"
                    + "-fx-text-fill: #92400E;"
            );

        } else {

            nextBookingLabel.setStyle(
                    "-fx-background-color: #F0FDF4;"
                    + "-fx-background-radius: 8px;"
                    + "-fx-text-fill: #166534;"
            );
        }
    }

    private void hideNextBooking() {

        nextBookingLabel.setText("");

        nextBookingLabel.setVisible(false);

        nextBookingLabel.setManaged(false);
    }

    private StartRequest buildRequest() {

        if (bookingRadio.isSelected()) {

            Booking booking =
                    bookingBox.getValue();

            if (booking == null) {

                throw new IllegalArgumentException(
                        "Выберите бронирование."
                );
            }

            if (!booking.isCurrent()) {

                throw new IllegalArgumentException(
                        "Бронирование сейчас недоступно "
                        + "для начала сессии."
                );
            }

            return new StartRequest(
                    booking.id(),
                    booking.tableId(),
                    booking.guestCount(),
                    booking.customerId()
            );
        }

        GameTable table =
                tableBox.getValue();

        if (table == null) {

            throw new IllegalArgumentException(
                    "Выберите игровой стол."
            );
        }

        if (!table.isAvailable()) {

            throw new IllegalArgumentException(
                    "Выбранный стол недоступен."
            );
        }

        int guests =
                guestCount.getValue();

        if (guests < 1
                || guests > table.capacity()) {

            throw new IllegalArgumentException(
                    "Допустимое количество гостей: "
                    + "от 1 до "
                    + table.capacity()
                    + "."
            );
        }

        Customer customer =
                customerBox.getValue();

        if (customer != null
                && !customer.active()) {

            throw new IllegalArgumentException(
                    "Выбранный клиент находится в архиве."
            );
        }

        return new StartRequest(
                null,
                table.id(),
                guests,
                customer == null
                        ? null
                        : customer.id()
        );
    }

    private String formatDateTime(
            String value
    ) {

        try {

            return OffsetDateTime.parse(value)

                    .atZoneSameInstant(STORE_ZONE)

                    .format(DATE_FORMAT);

        } catch (Exception error) {

            return value;
        }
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

    public record StartRequest(

            Integer bookingId,

            int tableId,

            int guestCount,

            Integer customerId

    ) {

        public boolean isFromBooking() {

            return bookingId != null;
        }
    }
}
