
package com.boardspace.views.reports;

import com.boardspace.components.MetricCard;
import com.boardspace.models.reports.*;
import com.boardspace.services.ReportService;
import com.boardspace.utils.*;

import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import static com.boardspace.utils.ReportUiUtils.*;

public final class GameZoneReportView extends VBox {

    private final ReportService service;

    private ReportPeriod period =
            ReportPeriod.lastThirtyDays();

    private ReportPeriod loadedPeriod;

    private boolean busy;

    private final Label statusLabel =
            new Label();

    private final MetricCard sessionsCard =
            new MetricCard(
                    "Игровых сессий",
                    "0",
                    "◷",
                    "За выбранный период"
            );

    private final MetricCard guestsCard =
            new MetricCard(
                    "Посещений гостями",
                    "0",
                    "♙",
                    "Суммарная посещаемость"
            );

    private final MetricCard revenueCard =
            new MetricCard(
                    "Выручка игровой зоны",
                    "0 ₽",
                    "₽",
                    "За выбранный период"
            );

    private final MetricCard averageCard =
            new MetricCard(
                    "Средняя стоимость сессии",
                    "0 ₽",
                    "≈",
                    "Средняя сумма оплаты"
            );

    private final LineChart<String, Number>
            attendanceChart =
                    lineChart(
                            "Дата",
                            "Количество"
                    );

    private final BarChart<String, Number>
            hoursChart =
                    barChart(
                            "Игровой стол",
                            "Часы"
                    );

    private final BarChart<String, Number>
            revenueChart =
                    barChart(
                            "Игровой стол",
                            "Выручка, ₽"
                    );

    private final TableView<TableReport>
            tablesTable = table(280);

    private final FlowPane exportActions =
            new FlowPane();

    public GameZoneReportView(
            ReportService service
    ) {

        this.service = service;

        setSpacing(16);

        setMinWidth(0);

        configureTable();

        hoursChart.setLegendVisible(false);

        revenueChart.setLegendVisible(false);

        getChildren().addAll(

                metrics(
                        sessionsCard,
                        guestsCard,
                        revenueCard,
                        averageCard
                ),

                panel(
                        "Динамика посещаемости",
                        attendanceChart
                ),

                panel(
                        "Продолжительность использования столов",
                        hoursChart
                ),

                panel(
                        "Выручка по игровым столам",
                        revenueChart
                ),

                panel(
                        "Подробная статистика столов",
                        tablesTable
                ),

                createExportActions(),

                statusLabel
        );

        statusLabel.setWrapText(true);

        statusLabel.getStyleClass().add(
                "report-status"
        );

        exportActions.setDisable(true);
    }

    private void configureTable() {

        tablesTable.getColumns().add(
                column(
                        "Стол",
                        TableReport::getTableLabel,
                        80
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Мест",
                        TableReport::capacity,
                        ReportUiUtils::number,
                        55
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Сессий",
                        TableReport::sessionsCount,
                        ReportUiUtils::number,
                        65
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Гостей",
                        TableReport::guestsCount,
                        ReportUiUtils::number,
                        65
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Часов",
                        TableReport::totalHours,
                        ReportUiUtils::number,
                        70
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Выручка",
                        TableReport::totalRevenue,
                        value -> money(
                                (BigDecimal) value
                        ),
                        120
                )
        );

        tablesTable.getColumns().add(
                numberColumn(
                        "Средняя оплата",
                        TableReport::averageSessionCost,
                        value -> money(
                                (BigDecimal) value
                        ),
                        130
                )
        );
    }

    private FlowPane createExportActions() {

        exportActions.setHgap(8);
        exportActions.setVgap(8);

        exportActions.getChildren().addAll(

                exportButton(
                        "Экспорт посещаемости",
                        () -> export("attendance")
                ),

                exportButton(
                        "Экспорт статистики столов",
                        () -> export("tables")
                )
        );

        return exportActions;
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
                "Формирование отчёта игровой зоны..."
        );

        AsyncExecutor.execute(

                () -> new GameZoneSnapshot(

                        service.getSummary(
                                requestedPeriod
                        ),

                        service.getAttendance(
                                requestedPeriod
                        ),

                        service.getTables(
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

                    updateAttendance(
                            result.attendance()
                    );

                    updateTables(
                            result.tables()
                    );

                    loadedPeriod = requestedPeriod;

                    setBusy(false);

                    statusLabel.setText(
                            "Отчёт игровой зоны сформирован."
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
                            "Ошибка обновления. "
                            + "Данные могут быть устаревшими."
                    );

                    AlertUtils.error(error);
                }
        );
    }

    private void updateMetrics(
            SummaryReport summary
    ) {

        sessionsCard.setValue(
                number(summary.sessionsCount())
        );

        guestsCard.setValue(
                number(summary.guestsCount())
        );

        revenueCard.setValue(
                money(summary.sessionsRevenue())
        );

        averageCard.setValue(
                money(summary.averageSessionCost())
        );
    }

    private void updateAttendance(
            List<AttendanceReport> attendance
    ) {

        XYChart.Series<String, Number> guests =
                new XYChart.Series<>();

        guests.setName("Гости");

        XYChart.Series<String, Number> sessions =
                new XYChart.Series<>();

        sessions.setName("Сессии");

        attendance.stream()
                .sorted(
                        Comparator.comparing(
                                AttendanceReport::getDate
                        )
                )
                .forEach(item -> {

                    String date =
                            item.getFormattedDate();

                    guests.getData().add(
                            new XYChart.Data<>(
                                    date,
                                    item.guestsCount()
                            )
                    );

                    sessions.getData().add(
                            new XYChart.Data<>(
                                    date,
                                    item.sessionsCount()
                            )
                    );
                });

        attendanceChart.getData().clear();

        attendanceChart.getData().add(guests);

        attendanceChart.getData().add(sessions);
    }

    private void updateTables(
            List<TableReport> tables
    ) {

        List<TableReport> sorted =
                tables.stream()
                        .sorted(
                                Comparator.comparingInt(
                                        TableReport::tableNumber
                                )
                        )
                        .toList();

        tablesTable.getItems().setAll(sorted);

        XYChart.Series<String, Number> hours =
                new XYChart.Series<>();

        hours.setName("Часы");

        XYChart.Series<String, Number> revenue =
                new XYChart.Series<>();

        revenue.setName("Выручка");

        for (TableReport table : sorted) {

            hours.getData().add(
                    new XYChart.Data<>(
                            table.getTableLabel(),
                            table.totalHours()
                    )
            );

            revenue.getData().add(
                    new XYChart.Data<>(
                            table.getTableLabel(),
                            table.totalRevenue()
                    )
            );
        }

        hoursChart.getData().clear();

        hoursChart.getData().add(hours);

        revenueChart.getData().clear();

        revenueChart.getData().add(revenue);
    }

    private void export(String reportType) {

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

        exportActions.setDisable(
                value
                || loadedPeriod == null
                || !loadedPeriod.equals(period)
        );
    }

    public boolean isBusy() {

        return busy;
    }

    private record GameZoneSnapshot(

            SummaryReport summary,

            List<AttendanceReport> attendance,

            List<TableReport> tables

    ) {
    }
}
