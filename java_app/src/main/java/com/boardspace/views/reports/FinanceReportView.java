
package com.boardspace.views.reports;

import com.boardspace.components.MetricCard;
import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.models.reports.RevenueReport;
import com.boardspace.models.reports.SummaryReport;
import com.boardspace.models.reports.PaymentReport;
import com.boardspace.services.ReportService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;
import com.boardspace.utils.CsvExportUtils;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.Priority;
import javafx.scene.layout.FlowPane;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Comparator;
import java.util.function.Function;

public final class FinanceReportView extends VBox {

    private final ReportService service;

    private ReportPeriod period =
            ReportPeriod.lastThirtyDays();

    private ReportPeriod loadedPeriod;

    private boolean busy;

    private final Label statusLabel =
            new Label();

    private final MetricCard totalCard =
            new MetricCard(
                    "Общая выручка",
                    "0 ₽",
                    "₽",
                    "За выбранный период"
            );

    private final MetricCard salesCard =
            new MetricCard(
                    "Продажи товаров",
                    "0 ₽",
                    "▤",
                    "Выручка магазина"
            );

    private final MetricCard sessionsCard =
            new MetricCard(
                    "Игровая зона",
                    "0 ₽",
                    "▣",
                    "Выручка от сессий"
            );

    private final MetricCard averageCard =
            new MetricCard(
                    "Средний чек",
                    "0 ₽",
                    "≈",
                    "Средняя сумма покупки"
            );

    private final MetricCard quantityCard =
            new MetricCard(
                    "Продано товаров",
                    "0",
                    "▦",
                    "Количество экземпляров"
            );

    private final MetricCard guestsCard =
            new MetricCard(
                    "Посещений гостями",
                    "0",
                    "♙",
                    "Посещаемость игровой зоны"
            );

    private final LineChart<String, Number> revenueChart =
            createRevenueChart();

    private final PieChart sourcesChart =
            new PieChart();

    private final PieChart paymentsChart =
            new PieChart();

    private final TableView<PaymentReport> paymentsTable =
            new TableView<>();

    private final FlowPane exportActions =
            new FlowPane();

    private static final NumberFormat MONEY_FORMAT =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public FinanceReportView(
            ReportService service
    ) {

        this.service = service;

        setSpacing(16);

        setAlignment(Pos.TOP_LEFT);

        setMinWidth(0);

        getChildren().addAll(
                createMetrics(),
                createPanel(
                        "Динамика выручки",
                        revenueChart
                ),
                createPieCharts(),
                createPanel(
                        "Статистика способов оплаты",
                        createPaymentsTable()
                ),
                createExportActions(),
                statusLabel
        );

        exportActions.setDisable(true);

        statusLabel.setWrapText(true);

        statusLabel.getStyleClass().add(
                "report-status"
        );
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

            grid.getColumnConstraints().add(
                    column
            );
        }

        List<MetricCard> cards = List.of(
                totalCard,
                salesCard,
                sessionsCard,
                averageCard,
                quantityCard,
                guestsCard
        );

        for (int i = 0; i < cards.size(); i++) {

            MetricCard card = cards.get(i);

            card.setMinWidth(0);

            card.setMaxWidth(
                    Double.MAX_VALUE
            );

            grid.add(
                    card,
                    i % 2,
                    i / 2
            );
        }

        return grid;
    }

    private static LineChart<String, Number>
            createRevenueChart() {

        CategoryAxis xAxis =
                new CategoryAxis();

        xAxis.setLabel("Дата");

        xAxis.setTickLabelRotation(-45);

        NumberAxis yAxis =
                new NumberAxis();

        yAxis.setLabel("Выручка, ₽");

        yAxis.setForceZeroInRange(true);

        LineChart<String, Number> chart =
                new LineChart<>(
                        xAxis,
                        yAxis
                );

        chart.setAnimated(false);

        chart.setCreateSymbols(false);

        chart.setLegendVisible(true);

        chart.setPrefHeight(340);

        chart.setMinWidth(0);

        chart.getStyleClass().add(
                "report-chart"
        );

        return chart;
    }

    private GridPane createPieCharts() {

        configurePieChart(sourcesChart);
        configurePieChart(paymentsChart);

        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        for (int i = 0; i < 2; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(50);
            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(
                    column
            );
        }

        grid.add(
                createPanel(
                        "Источники выручки",
                        sourcesChart
                ),
                0,
                0
        );

        grid.add(
                createPanel(
                        "Способы оплаты",
                        paymentsChart
                ),
                1,
                0
        );

        return grid;
    }

    private void configurePieChart(
            PieChart chart
    ) {

        chart.setAnimated(false);

        chart.setLabelsVisible(false);

        chart.setLegendVisible(true);

        chart.setPrefHeight(280);

        chart.setMinWidth(0);

        chart.getStyleClass().add(
                "report-chart"
        );
    }

    private TableView<PaymentReport>
            createPaymentsTable() {

        paymentsTable.getStyleClass().add(
                "data-table"
        );

        paymentsTable.setPrefHeight(200);

        paymentsTable.setMinWidth(0);

        paymentsTable.setPlaceholder(
                new Label(
                        "Нет данных за выбранный период"
                )
        );

        paymentsTable.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        paymentsTable.getColumns().add(
                createColumn(
                        "Способ оплаты",
                        PaymentReport::getPaymentLabel,
                        200
                )
        );

        paymentsTable.getColumns().add(
                createColumn(
                        "Продаж",
                        item -> String.valueOf(
                                item.salesCount()
                        ),
                        100
                )
        );

        paymentsTable.getColumns().add(
                createColumn(
                        "Выручка",
                        item -> formatMoney(
                                item.totalRevenue()
                        ),
                        150
                )
        );

        return paymentsTable;
    }

    private TableColumn<PaymentReport, String>
            createColumn(
                    String title,
                    Function<PaymentReport, String> extractor,
                    double width
            ) {

        TableColumn<PaymentReport, String> column =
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

    private VBox createPanel(
            String title,
            javafx.scene.Node node
    ) {

        Label label = new Label(title);

        label.getStyleClass().add(
                "report-section-title"
        );

        VBox panel = new VBox(
                12,
                label,
                node
        );

        panel.setMinWidth(0);

        panel.setMaxWidth(
                Double.MAX_VALUE
        );

        panel.getStyleClass().add(
                "report-panel"
        );

        return panel;
    }

    private FlowPane createExportActions() {

        exportActions.setHgap(8);
        exportActions.setVgap(8);

        exportActions.getChildren().addAll(
                createExportButton(
                        "Экспорт выручки",
                        "revenue"
                ),
                createExportButton(
                        "Экспорт сводки",
                        "summary"
                ),
                createExportButton(
                        "Экспорт способов оплаты",
                        "payments"
                )
        );

        return exportActions;
    }

    private Button createExportButton(
            String title,
            String reportType
    ) {

        Button button = new Button(title);

        button.getStyleClass().add(
                "button-secondary"
        );

        button.setOnAction(
                event -> {

                    if (busy
                            || loadedPeriod == null
                            || !loadedPeriod.equals(period)) {

                        return;
                    }

                    CsvExportUtils.export(
                            getScene().getWindow(),
                            service,
                            reportType,
                            loadedPeriod,
                            this::onExportBusyChanged
                    );
                }
        );

        return button;
    }

    public void loadData(
            ReportPeriod requestedPeriod
    ) {

        period = requestedPeriod;

        if (busy) {

            return;
        }

        startLoading(requestedPeriod);
    }

    private void startLoading(
            ReportPeriod requestedPeriod
    ) {

        setBusy(true);

        statusLabel.setText(
                "Формирование финансового отчёта..."
        );

        AsyncExecutor.execute(

                () -> new FinanceSnapshot(
                        service.getSummary(
                                requestedPeriod
                        ),
                        service.getRevenue(
                                requestedPeriod
                        ),
                        service.getPayments(
                                requestedPeriod
                        )
                ),

                result -> {

                    if (!requestedPeriod.equals(period)) {

                        startLoading(period);

                        return;
                    }

                    updateMetrics(
                            result.summary()
                    );

                    updateRevenueChart(
                            result.revenue()
                    );

                    updateSourcesChart(
                            result.summary()
                    );

                    updatePaymentsChart(
                            result.payments()
                    );

                    paymentsTable.getItems().setAll(
                            result.payments()
                    );

                    loadedPeriod = requestedPeriod;

                    setBusy(false);

                    statusLabel.setText(
                            "Финансовый отчёт сформирован."
                    );
                },

                error -> {

                    if (!requestedPeriod.equals(period)) {

                        startLoading(period);

                        return;
                    }

                    loadedPeriod = null;

                    setBusy(false);

                    statusLabel.setText(
                            "Не удалось обновить отчёт. "
                            + "Предыдущие данные могут "
                            + "оставаться на экране."
                    );

                    AlertUtils.error(error);
                }
        );
    }

    private void updateMetrics(
            SummaryReport summary
    ) {

        totalCard.setValue(
                formatMoney(
                        summary.totalRevenue()
                )
        );

        salesCard.setValue(
                formatMoney(
                        summary.salesRevenue()
                )
        );

        sessionsCard.setValue(
                formatMoney(
                        summary.sessionsRevenue()
                )
        );

        averageCard.setValue(
                formatMoney(
                        summary.averageCheck()
                )
        );

        quantityCard.setValue(
                String.valueOf(
                        summary.soldQuantity()
                )
        );

        guestsCard.setValue(
                String.valueOf(
                        summary.guestsCount()
                )
        );
    }

    private void updateRevenueChart(
            List<RevenueReport> revenue
    ) {

        XYChart.Series<String, Number> sales =
                new XYChart.Series<>();

        sales.setName("Продажи");

        XYChart.Series<String, Number> sessions =
                new XYChart.Series<>();

        sessions.setName("Игровая зона");

        XYChart.Series<String, Number> total =
                new XYChart.Series<>();

        total.setName("Общая выручка");

        revenue.stream()
                .sorted(
                        Comparator.comparing(
                                RevenueReport::getDate
                        )
                )
                .forEach(item -> {

                    String date =
                            item.getFormattedDate();

                    sales.getData().add(
                            new XYChart.Data<>(
                                    date,
                                    item.salesRevenue()
                            )
                    );

                    sessions.getData().add(
                            new XYChart.Data<>(
                                    date,
                                    item.sessionsRevenue()
                            )
                    );

                    total.getData().add(
                            new XYChart.Data<>(
                                    date,
                                    item.totalRevenue()
                            )
                    );
                });

        revenueChart.getData().clear();

        revenueChart.getData().add(sales);
        revenueChart.getData().add(sessions);
        revenueChart.getData().add(total);
    }

    private void updateSourcesChart(
            SummaryReport summary
    ) {

        sourcesChart.getData().clear();

        addPieData(
                sourcesChart,
                "Продажи товаров",
                summary.salesRevenue()
        );

        addPieData(
                sourcesChart,
                "Игровая зона",
                summary.sessionsRevenue()
        );
    }

    private void updatePaymentsChart(
            List<PaymentReport> payments
    ) {

        paymentsChart.getData().clear();

        for (PaymentReport payment : payments) {

            addPieData(
                    paymentsChart,
                    payment.getPaymentLabel(),
                    payment.totalRevenue()
            );
        }
    }

    private void addPieData(
            PieChart chart,
            String title,
            BigDecimal value
    ) {

        if (value == null
                || value.signum() <= 0) {

            return;
        }

        PieChart.Data data =
                new PieChart.Data(
                        title,
                        value.doubleValue()
                );

        chart.getData().add(data);

        data.nodeProperty().addListener(
                (obs, oldNode, newNode) -> {

                    if (newNode != null) {

                        Tooltip.install(
                                newNode,
                                new Tooltip(
                                        title
                                        + ": "
                                        + formatMoney(value)
                                )
                        );
                    }
                }
        );

        if (data.getNode() != null) {

            Tooltip.install(
                    data.getNode(),
                    new Tooltip(
                            title
                            + ": "
                            + formatMoney(value)
                    )
            );
        }
    }

    private void setBusy(boolean value) {

        busy = value;

        exportActions.setDisable(
                value
                || loadedPeriod == null
                || !loadedPeriod.equals(period)
        );
    }

    public boolean isBusy() {

        return busy;
    }

    private static String formatMoney(
            BigDecimal value
    ) {

        return MONEY_FORMAT.format(
                value == null
                        ? BigDecimal.ZERO
                        : value
        );
    }

    private record FinanceSnapshot(

            SummaryReport summary,

            List<RevenueReport> revenue,

            List<PaymentReport> payments

    ) {
    }

    private void onExportBusyChanged(
            boolean value
    ) {

        setBusy(value);

        if (!value
                && !period.equals(loadedPeriod)) {

            loadData(period);
        }
    }
}
