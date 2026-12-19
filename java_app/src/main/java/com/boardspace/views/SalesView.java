
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.SaleDetailsDialog;
import com.boardspace.models.*;
import com.boardspace.services.SaleService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class SalesView extends ScrollPane {

    private final SaleService service;

    private final VBox content = new VBox(16);

    private final TableView<Sale> table =
            new TableView<>();

    private final TextField searchField =
            new TextField();

    private final ComboBox<String> paymentFilter =
            new ComboBox<>();

    private final DatePicker startDate =
            new DatePicker();

    private final DatePicker endDate =
            new DatePicker();

    private final Label statusLabel =
            new Label();

    private final Label filteredTotalLabel =
            new Label();

    private final Button detailsButton =
            new Button("Подробнее");

    private final MetricCard salesCard =
            new MetricCard(
                    "Всего продаж",
                    "0",
                    "▤",
                    "За всё время"
            );

    private final MetricCard revenueCard =
            new MetricCard(
                    "Выручка магазина",
                    "0 ₽",
                    "₽",
                    "За всё время"
            );

    private final MetricCard quantityCard =
            new MetricCard(
                    "Продано товаров",
                    "0",
                    "▦",
                    "Количество экземпляров"
            );

    private final MetricCard averageCard =
            new MetricCard(
                    "Средний чек",
                    "0 ₽",
                    "≈",
                    "Средняя сумма покупки"
            );

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    private static final NumberFormat MONEY_FORMAT =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    private boolean busy;

    public SalesView(ApiClient apiClient) {

        service = new SaleService(apiClient);

        configurePage();

        content.getChildren().addAll(
                createHeading(),
                createMetrics(),
                createFilters(),
                createTable(),
                createActions(),
                filteredTotalLabel,
                statusLabel
        );

        setContent(content);

        updateButtons();

        loadData();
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

        filteredTotalLabel.getStyleClass().add(
                "sales-filtered-total"
        );

        filteredTotalLabel.setWrapText(true);

        statusLabel.setWrapText(true);
    }

    private HBox createHeading() {

        Label title = new Label(
                "История продаж"
        );

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Просмотр покупок и статистики магазина"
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

        Button refreshButton =
                new Button("Обновить");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadData()
        );

        HBox row = new HBox(
                12,
                heading,
                spacer,
                refreshButton
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private GridPane createMetrics() {

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        ColumnConstraints left =
                new ColumnConstraints();

        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);

        ColumnConstraints right =
                new ColumnConstraints();

        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);

        grid.getColumnConstraints().addAll(
                left,
                right
        );

        grid.add(salesCard, 0, 0);
        grid.add(revenueCard, 1, 0);
        grid.add(quantityCard, 0, 1);
        grid.add(averageCard, 1, 1);

        for (MetricCard card : List.of(
                salesCard,
                revenueCard,
                quantityCard,
                averageCard
        )) {

            card.setMinWidth(0);

            card.setMaxWidth(
                    Double.MAX_VALUE
            );
        }

        return grid;
    }

    private VBox createFilters() {

        searchField.setPromptText(
                "Поиск продажи..."
        );

        searchField.setPrefWidth(260);

        searchField.setOnAction(
                event -> loadData()
        );

        paymentFilter.getItems().setAll(
                "Все способы оплаты",
                "Наличные",
                "Банковская карта",
                "Система быстрых платежей"
        );

        paymentFilter.setValue(
                "Все способы оплаты"
        );

        paymentFilter.setPrefWidth(230);

        startDate.setPromptText("Дата с");
        endDate.setPromptText("Дата по");

        startDate.setPrefWidth(160);
        endDate.setPrefWidth(160);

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
                event -> resetFilters()
        );

        FlowPane fields = new FlowPane();

        fields.setHgap(10);
        fields.setVgap(10);

        fields.getChildren().addAll(
                createFilterField(
                        "Поиск",
                        searchField
                ),
                createFilterField(
                        "Способ оплаты",
                        paymentFilter
                ),
                createFilterField(
                        "Дата с",
                        startDate
                ),
                createFilterField(
                        "Дата по",
                        endDate
                )
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.getChildren().addAll(
                searchButton,
                resetButton
        );

        VBox panel = new VBox(
                12,
                fields,
                actions
        );

        panel.getStyleClass().add(
                "filter-panel"
        );

        return panel;
    }

    private VBox createFilterField(
            String title,
            Control control
    ) {

        Label label = new Label(title);

        label.getStyleClass().add(
                "sales-filter-label"
        );

        return new VBox(
                5,
                label,
                control
        );
    }

    private TableView<Sale> createTable() {

        table.getStyleClass().add(
                "data-table"
        );

        table.setPrefHeight(360);

        table.setMinWidth(0);

        table.setPlaceholder(
                new Label("Продажи не найдены")
        );

        table.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.getColumns().add(
                createColumn(
                        "№",
                        sale -> String.valueOf(
                                sale.id()
                        ),
                        45
                )
        );

        table.getColumns().add(
                createColumn(
                        "Дата и время",
                        Sale::getFormattedDate,
                        135
                )
        );

        table.getColumns().add(
                createColumn(
                        "Покупатель",
                        Sale::getCustomerLabel,
                        190
                )
        );

        table.getColumns().add(
                createPaymentColumn()
        );

        table.getColumns().add(
                createColumn(
                        "Товаров",
                        sale -> String.valueOf(
                                sale.totalQuantity()
                        ),
                        65
                )
        );

        table.getColumns().add(
                createColumn(
                        "Сумма",
                        sale -> formatMoney(
                                sale.totalAmount()
                        ),
                        110
                )
        );

        table.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateButtons()
                );

        table.setRowFactory(
                view -> {

                    TableRow<Sale> row =
                            new TableRow<>();

                    row.setOnMouseClicked(
                            event -> {

                                if (event.getClickCount() == 2
                                        && !row.isEmpty()
                                        && !busy) {

                                    openDetails(
                                            row.getItem()
                                    );
                                }
                            }
                    );

                    return row;
                }
        );

        return table;
    }

    private TableColumn<Sale, String>
            createPaymentColumn() {

        TableColumn<Sale, String> column =
                createColumn(
                        "Оплата",
                        sale -> switch (
                                sale.paymentMethod()
                        ) {
                            case "cash" -> "Наличные";
                            case "card" -> "Карта";
                            case "sbp" -> "СБП";
                            default -> "Неизвестно";
                        },
                        95
                );

        column.setCellFactory(
                view -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            String item,
                            boolean empty
                    ) {

                        super.updateItem(
                                item,
                                empty
                        );

                        setText(null);
                        setGraphic(null);

                        if (empty || item == null) {
                            return;
                        }

                        Label badge =
                                new Label(item);

                        badge.getStyleClass().add(
                                "payment-badge"
                        );

                        String style = switch (item) {

                            case "Наличные" ->
                                    "payment-cash";

                            case "Карта" ->
                                    "payment-card";

                            case "СБП" ->
                                    "payment-sbp";

                            default ->
                                    "payment-unknown";
                        };

                        badge.getStyleClass().add(
                                style
                        );

                        setGraphic(badge);
                    }
                }
        );

        return column;
    }

    private TableColumn<Sale, String> createColumn(
            String title,
            Function<Sale, String> extractor,
            double width
    ) {

        TableColumn<Sale, String> column =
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
                "button-primary"
        );

        detailsButton.setOnAction(
                event -> {

                    Sale selected =
                            table.getSelectionModel()
                                    .getSelectedItem();

                    if (selected != null) {

                        openDetails(selected);
                    }
                }
        );

        Button refreshButton =
                new Button("Обновить список");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadData()
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.getChildren().addAll(
                detailsButton,
                refreshButton
        );

        return actions;
    }

    private PaymentMethod getSelectedPayment() {

        String selected =
                paymentFilter.getValue();

        if (selected == null) {
            return null;
        }

        return switch (selected) {

            case "Наличные" ->
                    PaymentMethod.CASH;

            case "Банковская карта" ->
                    PaymentMethod.CARD;

            case "Система быстрых платежей" ->
                    PaymentMethod.SBP;

            default -> null;
        };
    }

    private void resetFilters() {

        searchField.clear();

        paymentFilter.setValue(
                "Все способы оплаты"
        );

        startDate.setValue(null);
        endDate.setValue(null);

        loadData();
    }

    private void loadData() {

        if (busy) {
            return;
        }

        String search =
                searchField.getText();

        PaymentMethod payment =
                getSelectedPayment();

        LocalDate start =
                startDate.getValue();

        LocalDate end =
                endDate.getValue();

        if (start != null
                && end != null
                && end.isBefore(start)) {

            AlertUtils.warning(
                    "Некорректный период",
                    "Дата окончания не может "
                    + "быть раньше даты начала."
            );

            return;
        }

        OffsetDateTime startAt =
                start == null
                        ? null
                        : start.atStartOfDay(STORE_ZONE)
                                .toOffsetDateTime();

        OffsetDateTime endAt =
                end == null
                        ? null
                        : end.plusDays(1)
                                .atStartOfDay(STORE_ZONE)
                                .toOffsetDateTime();

        setBusy(true);

        statusLabel.setText(
                "Загрузка истории продаж..."
        );

        AsyncExecutor.execute(

                () -> new SalesSnapshot(

                        service.getSales(
                                search,
                                payment,
                                startAt,
                                endAt,
                                null
                        ),

                        service.getStatistics()
                ),

                result -> {

                    List<Sale> sales =
                            result.sales()
                                    .stream()
                                    .filter(sale ->
                                            endAt == null
                                            || sale.getSaleDateTime()
                                                .isBefore(endAt)
                                    )
                                    .sorted(
                                            (first, second) ->
                                                    second
                                                        .getSaleDateTime()
                                                        .compareTo(
                                                            first
                                                                .getSaleDateTime()
                                                        )
                                    )
                                    .toList();

                    table.getItems().setAll(
                            sales
                    );

                    updateMetrics(
                            result.statistics()
                    );

                    updateFilteredTotal(sales);

                    setBusy(false);

                    statusLabel.setText(
                            "Найдено продаж: "
                            + sales.size()
                    );
                },

                this::showError
        );
    }

    private void updateMetrics(
            SaleStatistics statistics
    ) {

        salesCard.setValue(
                String.valueOf(
                        statistics.salesCount()
                )
        );

        revenueCard.setValue(
                formatMoney(
                        statistics.totalRevenue()
                )
        );

        quantityCard.setValue(
                String.valueOf(
                        statistics.totalQuantity()
                )
        );

        averageCard.setValue(
                formatMoney(
                        statistics.averageCheck()
                )
        );
    }

    private void updateFilteredTotal(
            List<Sale> sales
    ) {

        BigDecimal total = sales.stream()
                .map(Sale::totalAmount)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        long quantity = sales.stream()
                .mapToLong(Sale::totalQuantity)
                .sum();

        filteredTotalLabel.setText(
                "По выбранным фильтрам: "
                + sales.size()
                + " продаж  •  "
                + quantity
                + " товаров  •  "
                + formatMoney(total)
        );
    }

    private void openDetails(Sale sale) {

        if (busy) {
            return;
        }

        setBusy(true);

        statusLabel.setText(
                "Загрузка продажи №"
                + sale.id()
                + "..."
        );

        AsyncExecutor.execute(

                () -> new DetailsSnapshot(

                        service.getSaleDetails(
                                sale.id()
                        ),

                        service.getReceipt(
                                sale.id()
                        )
                ),

                result -> {

                    setBusy(false);

                    statusLabel.setText(
                            "Продажа №"
                            + sale.id()
                    );

                    SaleDetailsDialog dialog =
                            new SaleDetailsDialog(
                                    result.details(),
                                    result.receipt()
                            );

                    if (getScene() != null
                            && getScene().getWindow() != null) {

                        dialog.initOwner(
                                getScene().getWindow()
                        );
                    }

                    dialog.showAndWait();
                },

                this::showError
        );
    }

    private void updateButtons() {

        detailsButton.setDisable(
                busy
                || table.getSelectionModel()
                        .getSelectedItem() == null
        );
    }

    private void setBusy(boolean value) {

        busy = value;

        content.setDisable(value);

        updateButtons();
    }

    private void showError(Throwable error) {

        setBusy(false);

        statusLabel.setText(
                "Не удалось загрузить данные."
        );

        AlertUtils.error(error);
    }

    private static String formatMoney(
            BigDecimal amount
    ) {

        return MONEY_FORMAT.format(
                amount == null
                        ? BigDecimal.ZERO
                        : amount
        );
    }

    private record SalesSnapshot(

            List<Sale> sales,

            SaleStatistics statistics

    ) {
    }

    private record DetailsSnapshot(

            SaleDetails details,

            SaleReceipt receipt

    ) {
    }
}
