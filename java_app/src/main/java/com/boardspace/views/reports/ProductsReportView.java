
package com.boardspace.views.reports;

import com.boardspace.components.MetricCard;
import com.boardspace.models.reports.*;
import com.boardspace.services.ReportService;
import com.boardspace.utils.*;

import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.util.List;

import static com.boardspace.utils.ReportUiUtils.*;

public final class ProductsReportView extends VBox {

    private final ReportService service;

    private ReportPeriod period =
            ReportPeriod.lastThirtyDays();

    private ReportPeriod loadedPeriod;

    private boolean busy;

    private final Label statusLabel =
            new Label();

    private final MetricCard gamesCard =
            new MetricCard(
                    "Наименований",
                    "0",
                    "▤",
                    "Активный ассортимент"
            );

    private final MetricCard stockCard =
            new MetricCard(
                    "Товаров на складе",
                    "0",
                    "▦",
                    "Количество экземпляров"
            );

    private final MetricCard valueCard =
            new MetricCard(
                    "Стоимость запасов",
                    "0 ₽",
                    "₽",
                    "По розничным ценам"
            );

    private final MetricCard unavailableCard =
            new MetricCard(
                    "Нет в наличии",
                    "0",
                    "!",
                    "Товары с нулевым остатком"
            );

    private final BarChart<String, Number> topChart =
            barChart("Настольная игра", "Продано, шт.");

    private final PieChart categoriesChart =
            pieChart();

    private final PieChart stockChart =
            pieChart();

    private final TableView<TopGameReport> topTable =
            table(260);

    private final TableView<CategoryReport> categoryTable =
            table(230);

    private final TableView<StockReport> stockTable =
            table(320);

    private final FlowPane exportActions =
            new FlowPane();

    public ProductsReportView(
            ReportService service
    ) {

        this.service = service;

        setSpacing(16);

        setMinWidth(0);

        configureTables();

        topChart.setLegendVisible(false);

        Label stockNote = new Label(
                "Складские показатели отображают "
                + "текущее состояние запасов "
                + "и не зависят от выбранного периода."
        );

        stockNote.setWrapText(true);

        stockNote.getStyleClass().add(
                "report-status"
        );

        getChildren().addAll(

                panel(
                        "Популярные игры за период",
                        topChart,
                        topTable
                ),

                panel(
                        "Продажи по категориям",
                        categoriesChart,
                        categoryTable
                ),

                panel(
                        "Текущее состояние склада",
                        stockNote,
                        metrics(
                                gamesCard,
                                stockCard,
                                valueCard,
                                unavailableCard
                        ),
                        stockChart,
                        stockTable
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

    private void configureTables() {

        topTable.getColumns().add(
                column(
                        "Игра",
                        TopGameReport::title,
                        170
                )
        );

        topTable.getColumns().add(
                column(
                        "Категория",
                        TopGameReport::category,
                        140
                )
        );

        topTable.getColumns().add(
                numberColumn(
                        "Продано",
                        TopGameReport::soldQuantity,
                        ReportUiUtils::number,
                        75
                )
        );

        topTable.getColumns().add(
                numberColumn(
                        "Продаж",
                        TopGameReport::salesCount,
                        ReportUiUtils::number,
                        75
                )
        );

        topTable.getColumns().add(
                numberColumn(
                        "Выручка",
                        TopGameReport::totalRevenue,
                        value -> money(
                                (BigDecimal) value
                        ),
                        130
                )
        );

        categoryTable.getColumns().add(
                column(
                        "Категория",
                        CategoryReport::category,
                        220
                )
        );

        categoryTable.getColumns().add(
                numberColumn(
                        "Продано",
                        CategoryReport::soldQuantity,
                        ReportUiUtils::number,
                        100
                )
        );

        categoryTable.getColumns().add(
                numberColumn(
                        "Выручка",
                        CategoryReport::totalRevenue,
                        value -> money(
                                (BigDecimal) value
                        ),
                        150
                )
        );

        stockTable.getColumns().add(
                column(
                        "Игра",
                        StockReport::title,
                        170
                )
        );

        stockTable.getColumns().add(
                numberColumn(
                        "Цена",
                        StockReport::price,
                        value -> money(
                                (BigDecimal) value
                        ),
                        100
                )
        );

        stockTable.getColumns().add(
                numberColumn(
                        "Остаток",
                        StockReport::stock,
                        ReportUiUtils::number,
                        70
                )
        );

        stockTable.getColumns().add(
                numberColumn(
                        "Стоимость",
                        StockReport::stockValue,
                        value -> money(
                                (BigDecimal) value
                        ),
                        120
                )
        );

        stockTable.getColumns().add(
                column(
                        "Статус",
                        StockReport::getStatusLabel,
                        130
                )
        );
    }

    private FlowPane createExportActions() {

        exportActions.setHgap(8);
        exportActions.setVgap(8);

        exportActions.getChildren().addAll(

                exportButton(
                        "Экспорт популярных игр",
                        () -> export("top-games")
                ),

                exportButton(
                        "Экспорт категорий",
                        () -> export("categories")
                ),

                exportButton(
                        "Экспорт склада",
                        () -> export("stock")
                ),

                exportButton(
                        "Экспорт сводки склада",
                        () -> export("stock-summary")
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
                "Формирование отчёта по товарам..."
        );

        AsyncExecutor.execute(

                () -> new ProductsSnapshot(

                        service.getTopGames(
                                requestedPeriod
                        ),

                        service.getCategories(
                                requestedPeriod
                        ),

                        service.getStock(),

                        service.getStockSummary()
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
                            "Отчёт по товарам сформирован."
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

    private void updateData(
            ProductsSnapshot snapshot
    ) {

        topTable.getItems().setAll(
                snapshot.topGames()
        );

        categoryTable.getItems().setAll(
                snapshot.categories()
        );

        stockTable.getItems().setAll(
                snapshot.stock()
        );

        updateTopChart(
                snapshot.topGames()
        );

        updateCategoriesChart(
                snapshot.categories()
        );

        updateStock(
                snapshot.summary()
        );
    }

    private void updateTopChart(
            List<TopGameReport> games
    ) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Продано");

        for (TopGameReport game : games) {

            series.getData().add(
                    new XYChart.Data<>(
                            game.title(),
                            game.soldQuantity()
                    )
            );
        }

        topChart.getData().clear();

        topChart.getData().add(series);
    }

    private void updateCategoriesChart(
            List<CategoryReport> categories
    ) {

        categoriesChart.getData().clear();

        for (CategoryReport category : categories) {

            addPieData(
                    categoriesChart,
                    category.category(),
                    category.totalRevenue()
            );
        }
    }

    private void updateStock(
            StockSummaryReport summary
    ) {

        gamesCard.setValue(
                number(summary.gamesCount())
        );

        stockCard.setValue(
                number(summary.totalStock())
        );

        valueCard.setValue(
                money(summary.totalStockValue())
        );

        unavailableCard.setValue(
                number(summary.outOfStockCount())
        );

        stockChart.getData().clear();

        addStockSlice(
                "В наличии",
                summary.getInStockCount(),
                "#059669"
        );

        addStockSlice(
                "Мало товара",
                summary.lowStockCount(),
                "#F59E0B"
        );

        addStockSlice(
                "Нет в наличии",
                summary.outOfStockCount(),
                "#EF4444"
        );
    }

    private void addStockSlice(
            String title,
            long count,
            String color
    ) {

        if (count <= 0) {
            return;
        }

        PieChart.Data data =
                new PieChart.Data(title, count);

        data.nodeProperty().addListener(
                (obs, oldNode, newNode) -> {

                    if (newNode != null) {

                        newNode.setStyle(
                                "-fx-pie-color: "
                                + color + ";"
                        );
                    }
                }
        );

        stockChart.getData().add(data);

        if (data.getNode() != null) {

            data.getNode().setStyle(
                    "-fx-pie-color: "
                    + color + ";"
            );
        }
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

    private record ProductsSnapshot(

            List<TopGameReport> topGames,

            List<CategoryReport> categories,

            List<StockReport> stock,

            StockSummaryReport summary

    ) {
    }
}
