
package com.boardspace.views.reports;

import com.boardspace.components.MetricCard;
import com.boardspace.models.reports.CustomerReport;
import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.services.ReportService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;
import com.boardspace.utils.CsvExportUtils;
import com.boardspace.utils.ReportUiUtils;

import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static com.boardspace.utils.ReportUiUtils.*;

public final class CustomersReportView extends VBox {

    private final ReportService service;

    private ReportPeriod period =
            ReportPeriod.lastThirtyDays();

    private ReportPeriod loadedPeriod;

    private boolean busy;

    private final Label statusLabel =
            new Label();

    private final MetricCard customersCard =
            new MetricCard(
                    "Клиентов в отчёте",
                    "0",
                    "♙",
                    "Зарегистрированные клиенты"
            );

    private final MetricCard activityCard =
            new MetricCard(
                    "Клиентов с операциями",
                    "0",
                    "✓",
                    "Покупки или игровые сессии"
            );

    private final MetricCard purchasesCard =
            new MetricCard(
                    "Расходы на покупки",
                    "0 ₽",
                    "▤",
                    "За выбранный период"
            );

    private final MetricCard totalCard =
            new MetricCard(
                    "Общие расходы клиентов",
                    "0 ₽",
                    "₽",
                    "Покупки и игровые сессии"
            );

    private final BarChart<String, Number>
            customersChart =
                    barChart(
                            "Клиент",
                            "Расходы, ₽"
                    );

    private final TableView<CustomerReport>
            customersTable = table(340);

    private final Button exportButton =
            new Button(
                    "Экспорт отчёта по клиентам"
            );

    public CustomersReportView(
            ReportService service
    ) {

        this.service = service;

        setSpacing(16);

        setMinWidth(0);

        configureTable();

        configureExport();

        customersChart.setLegendVisible(false);

        Label note = new Label(
                "Отчёт учитывает зарегистрированных "
                + "клиентов. Покупки и посещения "
                + "без регистрации в эту статистику "
                + "не входят."
        );

        note.setWrapText(true);

        note.getStyleClass().add(
                "report-status"
        );

        statusLabel.setWrapText(true);

        statusLabel.getStyleClass().add(
                "report-status"
        );

        getChildren().addAll(

                note,

                metrics(
                        customersCard,
                        activityCard,
                        purchasesCard,
                        totalCard
                ),

                panel(
                        "Топ-10 клиентов по расходам",
                        customersChart
                ),

                panel(
                        "Подробная статистика клиентов",
                        customersTable
                ),

                actions(exportButton),

                statusLabel
        );
    }

    private void configureTable() {

        customersTable.getColumns().add(
                column(
                        "ФИО",
                        CustomerReport::fullName,
                        200
                )
        );

        customersTable.getColumns().add(
                numberColumn(
                        "Покупок",
                        CustomerReport::salesCount,
                        ReportUiUtils::number,
                        70
                )
        );

        customersTable.getColumns().add(
                numberColumn(
                        "На покупки",
                        CustomerReport::purchasesTotal,
                        value -> money(
                                (BigDecimal) value
                        ),
                        110
                )
        );

        customersTable.getColumns().add(
                numberColumn(
                        "Сессий",
                        CustomerReport::sessionsCount,
                        ReportUiUtils::number,
                        65
                )
        );

        customersTable.getColumns().add(
                numberColumn(
                        "На сессии",
                        CustomerReport::sessionsTotal,
                        value -> money(
                                (BigDecimal) value
                        ),
                        110
                )
        );

        customersTable.getColumns().add(
                numberColumn(
                        "Всего",
                        CustomerReport::totalSpent,
                        value -> money(
                                (BigDecimal) value
                        ),
                        120
                )
        );

        customersTable.getColumns().add(
                column(
                        "Статус",
                        CustomerReport::getStatusLabel,
                        90
                )
        );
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
                "Формирование отчёта по клиентам..."
        );

        AsyncExecutor.execute(

                () -> service.getCustomers(
                        requestedPeriod
                ),

                result -> {

                    if (!requestedPeriod.equals(period)) {

                        startLoading(period);

                        return;
                    }

                    updateData(result);

                    loadedPeriod = requestedPeriod;

                    setBusy(false);

                    statusLabel.setText(
                            "Отчёт сформирован. Клиентов: "
                            + result.size()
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
                            + "Данные могут быть устаревшими."
                    );

                    AlertUtils.error(error);
                }
        );
    }

    private void updateData(
            List<CustomerReport> customers
    ) {

        List<CustomerReport> sorted =
                customers.stream()
                        .sorted(
                                Comparator.comparing(
                                        customer ->
                                            safeAmount(
                                                customer.totalSpent()
                                            ),
                                        Comparator.reverseOrder()
                                )
                        )
                        .toList();

        customersTable.getItems().setAll(
                sorted
        );

        updateMetrics(sorted);

        updateChart(sorted);
    }

    private void updateMetrics(
            List<CustomerReport> customers
    ) {

        long activeCustomers =
                customers.stream()
                        .filter(
                                customer ->
                                    customer.salesCount() > 0
                                    || customer.sessionsCount() > 0
                        )
                        .count();

        BigDecimal purchases =
                customers.stream()
                        .map(CustomerReport::purchasesTotal)
                        .map(CustomersReportView::safeAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal total =
                customers.stream()
                        .map(CustomerReport::totalSpent)
                        .map(CustomersReportView::safeAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        customersCard.setValue(
                number(customers.size())
        );

        activityCard.setValue(
                number(activeCustomers)
        );

        purchasesCard.setValue(
                money(purchases)
        );

        totalCard.setValue(
                money(total)
        );
    }

    private void updateChart(
            List<CustomerReport> customers
    ) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Расходы");

        customers.stream()
                .filter(
                        customer ->
                            safeAmount(
                                customer.totalSpent()
                            ).signum() > 0
                )
                .limit(10)
                .forEach(customer -> {

                    String label =
                            shortName(
                                    customer.fullName()
                            )
                            + " (#"
                            + customer.customerId()
                            + ")";

                    series.getData().add(
                            new XYChart.Data<>(
                                    label,
                                    safeAmount(
                                        customer.totalSpent()
                                    )
                            )
                    );
                });

        customersChart.getData().clear();

        customersChart.getData().add(
                series
        );
    }

    private String shortName(
            String fullName
    ) {

        if (fullName == null
                || fullName.isBlank()) {

            return "Клиент";
        }

        String[] parts =
                fullName.trim().split("\\s+");

        StringBuilder result =
                new StringBuilder(parts[0]);

        for (int i = 1; i < parts.length; i++) {

            result.append(" ")
                    .append(parts[i].charAt(0))
                    .append(".");
        }

        return result.toString();
    }

    private static BigDecimal safeAmount(
            BigDecimal amount
    ) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }

    private void configureExport() {

        exportButton.getStyleClass().add(
                "button-secondary"
        );

        exportButton.setDisable(true);

        exportButton.setOnAction(
                event -> export()
        );
    }

    private void export() {

        if (busy
                || loadedPeriod == null
                || !loadedPeriod.equals(period)) {

            return;
        }

        CsvExportUtils.export(
                getScene().getWindow(),
                service,
                "customers",
                loadedPeriod,
                this::onExportBusyChanged
        );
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

    private void setBusy(boolean value) {

        busy = value;

        exportButton.setDisable(
                value
                || loadedPeriod == null
                || !loadedPeriod.equals(period)
        );
    }

    public boolean isBusy() {

        return busy;
    }
}
