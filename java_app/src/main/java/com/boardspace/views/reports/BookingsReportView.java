
package com.boardspace.views.reports;

import com.boardspace.components.MetricCard;
import com.boardspace.models.reports.BookingReport;
import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.services.ReportService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;
import com.boardspace.utils.CsvExportUtils;

import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;

import static com.boardspace.utils.ReportUiUtils.*;

public final class BookingsReportView extends VBox {

    private final ReportService service;

    private ReportPeriod period =
            ReportPeriod.lastThirtyDays();

    private ReportPeriod loadedPeriod;

    private boolean busy;

    private final Label statusLabel =
            new Label();

    private final MetricCard totalCard =
            new MetricCard(
                    "Всего бронирований",
                    "0",
                    "▤",
                    "За выбранный период"
            );

    private final MetricCard confirmedCard =
            new MetricCard(
                    "Подтверждено",
                    "0",
                    "✓",
                    "Подтверждённые бронирования"
            );

    private final MetricCard completedCard =
            new MetricCard(
                    "Завершено",
                    "0",
                    "✓",
                    "Состоявшиеся бронирования"
            );

    private final MetricCard cancelledCard =
            new MetricCard(
                    "Отменено",
                    "0",
                    "×",
                    "Отменённые бронирования"
            );

    private final MetricCard cancellationCard =
            new MetricCard(
                    "Процент отмен",
                    "0%",
                    "%",
                    "Доля отменённых бронирований"
            );

    private final MetricCard completionCard =
            new MetricCard(
                    "Процент завершения",
                    "0%",
                    "%",
                    "Доля завершённых бронирований"
            );

    private final PieChart statusChart =
            pieChart();

    private final VBox distribution =
            new VBox(16);

    private final Label emptyLabel =
            new Label(
                    "Нет бронирований за выбранный период"
            );

    private final Button exportButton =
            new Button(
                    "Экспорт бронирований"
            );

    public BookingsReportView(
            ReportService service
    ) {

        this.service = service;

        setSpacing(16);

        setMinWidth(0);

        configureExport();

        statusChart.setLegendVisible(false);

        emptyLabel.getStyleClass().add(
                "report-status"
        );

        emptyLabel.setWrapText(true);

        emptyLabel.setVisible(false);

        emptyLabel.setManaged(false);

        Label note = new Label(
                "Подтверждённые бронирования могут "
                + "включать записи с истёкшим сроком, "
                + "если их статус не был изменён."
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

                metrics(
                        totalCard,
                        confirmedCard,
                        completedCard,
                        cancelledCard,
                        cancellationCard,
                        completionCard
                ),

                panel(
                        "Распределение бронирований",
                        emptyLabel,
                        statusChart,
                        distribution
                ),

                note,

                actions(exportButton),

                statusLabel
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
                "Формирование отчёта "
                + "по бронированиям..."
        );

        AsyncExecutor.execute(

                () -> service.getBookings(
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
                            "Отчёт по бронированиям "
                            + "сформирован."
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
            BookingReport report
    ) {

        long total =
                report.totalBookings();

        totalCard.setValue(
                number(total)
        );

        confirmedCard.setValue(
                number(
                        report.confirmedBookings()
                )
        );

        completedCard.setValue(
                number(
                        report.completedBookings()
                )
        );

        cancelledCard.setValue(
                number(
                        report.cancelledBookings()
                )
        );

        cancellationCard.setValue(
                number(
                        percentage(
                                report.cancelledBookings(),
                                total
                        )
                ) + "%"
        );

        completionCard.setValue(
                number(
                        percentage(
                                report.completedBookings(),
                                total
                        )
                ) + "%"
        );

        boolean empty = total == 0;

        emptyLabel.setVisible(empty);

        emptyLabel.setManaged(empty);

        statusChart.setVisible(!empty);

        statusChart.setManaged(!empty);

        updateChart(report);

        updateDistribution(report);
    }

    private double percentage(
            long count,
            long total
    ) {

        if (total <= 0) {

            return 0;
        }

        return count * 100.0 / total;
    }

    private void updateChart(
            BookingReport report
    ) {

        statusChart.getData().clear();

        addSlice(
                "Подтверждено",
                report.confirmedBookings(),
                "#3B82F6"
        );

        addSlice(
                "Завершено",
                report.completedBookings(),
                "#059669"
        );

        addSlice(
                "Отменено",
                report.cancelledBookings(),
                "#EF4444"
        );
    }

    private void addSlice(
            String title,
            long count,
            String color
    ) {

        if (count <= 0) {

            return;
        }

        PieChart.Data data =
                new PieChart.Data(
                        title,
                        count
                );

        data.nodeProperty().addListener(

                (obs, oldNode, newNode) -> {

                    if (newNode != null) {

                        newNode.setStyle(
                                "-fx-pie-color: "
                                + color
                                + ";"
                        );

                        Tooltip.install(
                                newNode,
                                new Tooltip(
                                        title + ": " + count
                                )
                        );
                    }
                }
        );

        statusChart.getData().add(data);

        if (data.getNode() != null) {

            data.getNode().setStyle(
                    "-fx-pie-color: "
                    + color
                    + ";"
            );
        }
    }

    private void updateDistribution(
            BookingReport report
    ) {

        long total =
                report.totalBookings();

        distribution.getChildren().setAll(

                createDistributionRow(
                        "Подтверждено",
                        report.confirmedBookings(),
                        total,
                        "#3B82F6"
                ),

                createDistributionRow(
                        "Завершено",
                        report.completedBookings(),
                        total,
                        "#059669"
                ),

                createDistributionRow(
                        "Отменено",
                        report.cancelledBookings(),
                        total,
                        "#EF4444"
                )
        );
    }

    private VBox createDistributionRow(
            String title,
            long count,
            long total,
            String color
    ) {

        double ratio = total <= 0
                ? 0
                : (double) count / total;

        Label name = new Label(title);

        name.getStyleClass().add(
                "report-field-label"
        );

        Label value = new Label(

                number(count)

                + " ("

                + number(
                        percentage(count, total)
                )

                + "%)"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox heading = new HBox(
                10,
                name,
                spacer,
                value
        );

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        ProgressBar progress =
                new ProgressBar(ratio);

        progress.setMaxWidth(
                Double.MAX_VALUE
        );

        progress.setPrefHeight(14);

        progress.getStyleClass().add(
                "report-progress"
        );

        progress.setStyle(
                "-fx-accent: "
                + color
                + ";"
        );

        return new VBox(
                7,
                heading,
                progress
        );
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

                "bookings",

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
