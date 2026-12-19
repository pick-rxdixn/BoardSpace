
package com.boardspace.dialogs;

import com.boardspace.models.Booking;
import com.boardspace.models.Customer;
import com.boardspace.models.GameTable;
import com.boardspace.services.BookingService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BookingDialog
        extends Dialog<Map<String, Object>> {

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    private final BookingService service;

    private final Booking booking;

    private final ComboBox<Customer> customerBox =
            new ComboBox<>();

    private final ComboBox<GameTable> tableBox =
            new ComboBox<>();

    private final DatePicker startDate =
            new DatePicker();

    private final DatePicker endDate =
            new DatePicker();

    private final TextField startTime =
            new TextField();

    private final TextField endTime =
            new TextField();

    private final Spinner<Integer> guestCount =
            new Spinner<>(1, 100, 2);

    private final TextArea notes =
            new TextArea();

    private final Label rateLabel =
            new Label("—");

    private final Label capacityLabel =
            new Label("—");

    private final Label costLabel =
            new Label("—");

    private final Label calculationStatus =
            new Label();

    private final Button calculateButton =
            new Button("Рассчитать стоимость");

    private final ButtonType saveButtonType =
            new ButtonType(
                    "Сохранить",
                    ButtonBar.ButtonData.OK_DONE
            );

    private Map<String, Object> resultData;

    public BookingDialog(
            BookingService service,
            List<Customer> customers,
            List<GameTable> tables,
            Booking booking
    ) {

        this.service = service;
        this.booking = booking;

        setTitle(
                booking == null
                        ? "Новое бронирование"
                        : "Редактирование бронирования"
        );

        setHeaderText(
                booking == null
                        ? "Запланировать посещение игровой зоны"
                        : "Изменить параметры бронирования №"
                                + booking.id()
        );

        setResizable(true);

        getDialogPane().setPrefWidth(620);
        getDialogPane().setPrefHeight(650);

        getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        configureFields(customers, tables);

        fillInitialValues();

        getDialogPane().setContent(
                createContent()
        );

        configureListeners();

        updateTableInformation();
        updateEstimatedCost();

        Node saveButton = getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    try {

                        resultData = buildData();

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
                button -> button == saveButtonType
                        ? resultData
                        : null
        );
    }

    private void configureFields(
            List<Customer> customers,
            List<GameTable> tables
    ) {

        customerBox.getItems().setAll(
                customers.stream()
                        .filter(customer ->
                                customer.active()
                                || (booking != null
                                && customer.id()
                                == booking.customerId())
                        )
                        .toList()
        );

        tableBox.getItems().setAll(
                tables.stream()
                        .filter(table ->
                                table.active()
                                || (booking != null
                                && table.id()
                                == booking.tableId())
                        )
                        .toList()
        );

        customerBox.setPromptText(
                "Выберите клиента"
        );

        tableBox.setPromptText(
                "Выберите игровой стол"
        );

        customerBox.setMaxWidth(
                Double.MAX_VALUE
        );

        tableBox.setMaxWidth(
                Double.MAX_VALUE
        );

        startDate.setMaxWidth(
                Double.MAX_VALUE
        );

        endDate.setMaxWidth(
                Double.MAX_VALUE
        );

        startTime.setPromptText("ЧЧ:ММ");
        endTime.setPromptText("ЧЧ:ММ");

        startTime.setPrefWidth(100);
        endTime.setPrefWidth(100);

        guestCount.setEditable(false);

        guestCount.setMaxWidth(
                Double.MAX_VALUE
        );

        notes.setPromptText(
                "Дополнительная информация"
        );

        notes.setWrapText(true);
        notes.setPrefRowCount(3);

        costLabel.setStyle(
                "-fx-font-size: 24px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        calculationStatus.setWrapText(true);

        calculationStatus.setStyle(
                "-fx-text-fill: #64748B;"
        );

        calculateButton.getStyleClass().add(
                "button-secondary"
        );

        calculateButton.setOnAction(
                event -> calculateOnServer()
        );
    }

    private void fillInitialValues() {

        if (booking == null) {

            ZonedDateTime start =
                    ZonedDateTime.now(STORE_ZONE)
                            .plusHours(1)
                            .withMinute(0)
                            .withSecond(0)
                            .withNano(0);

            ZonedDateTime end =
                    start.plusHours(2);

            startDate.setValue(
                    start.toLocalDate()
            );

            endDate.setValue(
                    end.toLocalDate()
            );

            startTime.setText(
                    start.format(TIME_FORMAT)
            );

            endTime.setText(
                    end.format(TIME_FORMAT)
            );

            return;
        }

        customerBox.getItems().stream()

                .filter(customer ->
                        customer.id()
                                == booking.customerId()
                )

                .findFirst()

                .ifPresent(
                        customerBox::setValue
                );

        tableBox.getItems().stream()

                .filter(table ->
                        table.id()
                                == booking.tableId()
                )

                .findFirst()

                .ifPresent(
                        tableBox::setValue
                );

        ZonedDateTime start =
                booking.getStartDateTime()
                        .atZoneSameInstant(STORE_ZONE);

        ZonedDateTime end =
                booking.getEndDateTime()
                        .atZoneSameInstant(STORE_ZONE);

        startDate.setValue(
                start.toLocalDate()
        );

        endDate.setValue(
                end.toLocalDate()
        );

        startTime.setText(
                start.format(TIME_FORMAT)
        );

        endTime.setText(
                end.format(TIME_FORMAT)
        );

        guestCount.getValueFactory()
                .setValue(
                        booking.guestCount()
                );

        notes.setText(
                booking.notes() == null
                        ? ""
                        : booking.notes()
        );
    }

    private ScrollPane createContent() {

        GridPane form = new GridPane();

        form.setHgap(16);
        form.setVgap(14);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(130);

        ColumnConstraints fields =
                new ColumnConstraints();

        fields.setHgrow(
                Priority.ALWAYS
        );

        fields.setFillWidth(true);

        form.getColumnConstraints().addAll(
                labels,
                fields
        );

        HBox startRow = new HBox(
                8,
                startDate,
                startTime
        );

        HBox.setHgrow(
                startDate,
                Priority.ALWAYS
        );

        HBox endRow = new HBox(
                8,
                endDate,
                endTime
        );

        HBox.setHgrow(
                endDate,
                Priority.ALWAYS
        );

        form.addRow(
                0,
                new Label("Клиент *"),
                customerBox
        );

        form.addRow(
                1,
                new Label("Игровой стол *"),
                tableBox
        );

        form.addRow(
                2,
                new Label("Вместимость"),
                capacityLabel
        );

        form.addRow(
                3,
                new Label("Тариф"),
                rateLabel
        );

        form.addRow(
                4,
                new Label("Начало *"),
                startRow
        );

        form.addRow(
                5,
                new Label("Окончание *"),
                endRow
        );

        form.addRow(
                6,
                new Label("Количество гостей *"),
                guestCount
        );

        form.addRow(
                7,
                new Label("Примечание"),
                notes
        );

        Label timeZoneLabel = new Label(
                "Время указано по Москве (UTC+3)"
        );

        timeZoneLabel.setStyle(
                "-fx-text-fill: #64748B;"
        );

        Label costTitle = new Label(
                "Предварительная стоимость"
        );

        costTitle.setStyle(
                "-fx-font-weight: bold;"
        );

        VBox costInfo = new VBox(
                6,
                costTitle,
                costLabel
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox costRow = new HBox(
                12,
                costInfo,
                spacer,
                calculateButton
        );

        costRow.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox costPanel = new VBox(
                10,
                costRow,
                calculationStatus
        );

        costPanel.setPadding(
                new Insets(16)
        );

        costPanel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-color: #A7F3D0;"
                + "-fx-border-radius: 10px;"
        );

        VBox content = new VBox(
                16,
                form,
                timeZoneLabel,
                new Separator(),
                costPanel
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

    private void configureListeners() {

        tableBox.valueProperty().addListener(
                (obs, oldValue, newValue) -> {

                    updateTableInformation();

                    updateEstimatedCost();
                }
        );

        startDate.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateEstimatedCost()
        );

        endDate.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateEstimatedCost()
        );

        startTime.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateEstimatedCost()
        );

        endTime.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateEstimatedCost()
        );

        guestCount.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        updateEstimatedCost()
        );
    }

    private void updateTableInformation() {

        GameTable table =
                tableBox.getValue();

        if (table == null) {

            capacityLabel.setText("—");
            rateLabel.setText("—");

            return;
        }

        capacityLabel.setText(
                table.capacity() + " чел."
        );

        rateLabel.setText(
                formatMoney(
                        table.hourlyRate()
                ) + " / час"
        );
    }

    private OffsetDateTime parseDateTime(
            DatePicker datePicker,
            TextField timeField
    ) {

        if (datePicker.getValue() == null) {

            throw new IllegalArgumentException(
                    "Укажите дату посещения."
            );
        }

        LocalTime time;

        try {

            time = LocalTime.parse(
                    timeField.getText().trim(),
                    TIME_FORMAT
            );

        } catch (Exception error) {

            throw new IllegalArgumentException(
                    "Введите время в формате ЧЧ:ММ."
            );
        }

        return LocalDateTime.of(
                        datePicker.getValue(),
                        time
                )

                .atZone(STORE_ZONE)

                .toOffsetDateTime();
    }

    private OffsetDateTime getStartAt() {

        return parseDateTime(
                startDate,
                startTime
        );
    }

    private OffsetDateTime getEndAt() {

        return parseDateTime(
                endDate,
                endTime
        );
    }

    private void updateEstimatedCost() {

        calculationStatus.setText("");

        GameTable table =
                tableBox.getValue();

        if (table == null) {

            costLabel.setText("—");

            return;
        }

        try {

            OffsetDateTime start =
                    getStartAt();

            OffsetDateTime end =
                    getEndAt();

            if (!end.isAfter(start)) {

                costLabel.setText("—");

                calculationStatus.setText(
                        "Окончание должно быть позже начала."
                );

                return;
            }

            long minutes = Duration.between(
                    start,
                    end
            ).toMinutes();

            BigDecimal cost =
                    table.hourlyRate()

                            .multiply(
                                    BigDecimal.valueOf(
                                            minutes
                                    )
                            )

                            .divide(
                                    BigDecimal.valueOf(60),
                                    2,
                                    RoundingMode.HALF_UP
                            );

            costLabel.setText(
                    formatMoney(cost)
            );

            if (guestCount.getValue()
                    > table.capacity()) {

                calculationStatus.setText(
                        "Количество гостей превышает "
                        + "вместимость стола."
                );

            } else {

                calculationStatus.setText(
                        "Предварительный расчёт. "
                        + "Доступность проверяется сервером."
                );
            }

        } catch (Exception error) {

            costLabel.setText("—");

            calculationStatus.setText(
                    "Укажите корректные дату и время."
            );
        }
    }

    private void validateBookingFields() {

        GameTable table =
                tableBox.getValue();

        if (table == null) {

            throw new IllegalArgumentException(
                    "Выберите игровой стол."
            );
        }

        if (!table.active()) {

            throw new IllegalArgumentException(
                    "Выбранный стол недоступен."
            );
        }

        OffsetDateTime start =
                getStartAt();

        OffsetDateTime end =
                getEndAt();

        if (!start.isAfter(
                OffsetDateTime.now()
        )) {

            throw new IllegalArgumentException(
                    "Начало бронирования должно "
                    + "быть в будущем."
            );
        }

        if (!end.isAfter(start)) {

            throw new IllegalArgumentException(
                    "Окончание должно быть позже начала."
            );
        }

        if (guestCount.getValue()
                > table.capacity()) {

            throw new IllegalArgumentException(
                    "Вместимость выбранного стола: "
                    + table.capacity()
                    + " чел."
            );
        }
    }

    private void calculateOnServer() {

        try {

            validateBookingFields();

            GameTable table =
                    tableBox.getValue();

            OffsetDateTime start =
                    getStartAt();

            OffsetDateTime end =
                    getEndAt();

            int guests =
                    guestCount.getValue();

            calculateButton.setDisable(true);

            calculationStatus.setText(
                    "Выполняется расчёт..."
            );

            AsyncExecutor.execute(

                    () -> service.calculateBooking(
                            table.id(),
                            start,
                            end,
                            guests
                    ),

                    result -> {

                        calculateButton.setDisable(false);

                        try {

                            if (table.equals(
                                    tableBox.getValue()
                            )
                                    && start.equals(getStartAt())
                                    && end.equals(getEndAt())
                                    && guests == guestCount.getValue()) {

                                costLabel.setText(
                                        formatMoney(
                                                result.estimatedCost()
                                        )
                                );

                                calculationStatus.setText(
                                        "Стоимость рассчитана сервером."
                                );
                            }

                        } catch (Exception error) {

                            updateEstimatedCost();
                        }
                    },

                    error -> {

                        calculateButton.setDisable(false);

                        calculationStatus.setText(
                                "Не удалось выполнить расчёт."
                        );

                        AlertUtils.error(error);
                    }
            );

        } catch (Exception error) {

            AlertUtils.warning(
                    "Проверьте данные",
                    error.getMessage()
            );
        }
    }

    private Map<String, Object> buildData() {

        validateBookingFields();

        Customer customer =
                customerBox.getValue();

        if (customer == null) {

            throw new IllegalArgumentException(
                    "Выберите клиента."
            );
        }

        if (!customer.active()) {

            throw new IllegalArgumentException(
                    "Выбранный клиент находится в архиве."
            );
        }

        Map<String, Object> data =
                new HashMap<>();

        data.put(
                "customer_id",
                customer.id()
        );

        data.put(
                "table_id",
                tableBox.getValue().id()
        );

        data.put(
                "start_at",
                getStartAt().toString()
        );

        data.put(
                "end_at",
                getEndAt().toString()
        );

        data.put(
                "guest_count",
                guestCount.getValue()
        );

        data.put(
                "notes",
                notes.getText().isBlank()
                        ? null
                        : notes.getText().trim()
        );

        return data;
    }

    private String formatMoney(
            BigDecimal value
    ) {

        return value.setScale(
                        2,
                        RoundingMode.HALF_UP
                )

                .toPlainString()

                .replace(".", ",")

                + " ₽";
    }
}
