
package com.boardspace.utils;

import com.boardspace.components.MetricCard;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;

public final class ReportUiUtils {

    private ReportUiUtils() {
    }

    public static String money(BigDecimal value) {

        return NumberFormat
                .getCurrencyInstance(
                        Locale.forLanguageTag("ru-RU")
                )
                .format(
                        value == null
                                ? BigDecimal.ZERO
                                : value
                );
    }

    public static String number(Number value) {

        NumberFormat format =
                NumberFormat.getNumberInstance(
                        Locale.forLanguageTag("ru-RU")
                );

        format.setMaximumFractionDigits(2);

        return format.format(
                value == null ? 0 : value
        );
    }

    public static VBox panel(
            String title,
            Node... nodes
    ) {

        Label label = new Label(title);

        label.getStyleClass().add(
                "report-section-title"
        );

        VBox panel = new VBox(12);

        panel.getStyleClass().add(
                "report-panel"
        );

        panel.setMinWidth(0);

        panel.setMaxWidth(Double.MAX_VALUE);

        panel.getChildren().add(label);

        panel.getChildren().addAll(nodes);

        return panel;
    }

    public static GridPane metrics(
            MetricCard... cards
    ) {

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

        for (int i = 0; i < cards.length; i++) {

            cards[i].setMinWidth(0);

            cards[i].setMaxWidth(
                    Double.MAX_VALUE
            );

            grid.add(
                    cards[i],
                    i % 2,
                    i / 2
            );
        }

        return grid;
    }

    public static <T> TableView<T> table(
            double height
    ) {

        TableView<T> table = new TableView<>();

        table.getStyleClass().add(
                "data-table"
        );

        table.setPrefHeight(height);

        table.setMinWidth(0);

        table.setPlaceholder(
                new Label("Нет данных")
        );

        table.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        return table;
    }

    public static <T> TableColumn<T, String> column(
            String title,
            Function<T, String> extractor,
            double width
    ) {

        TableColumn<T, String> column =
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

    public static <T> TableColumn<T, Number>
            numberColumn(
                    String title,
                    Function<T, Number> extractor,
                    Function<Number, String> formatter,
                    double width
            ) {

        TableColumn<T, Number> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell ->
                    new javafx.beans.property
                        .ReadOnlyObjectWrapper<>(
                            extractor.apply(
                                    cell.getValue()
                            )
                        )
        );

        column.setCellFactory(
                view -> new TableCell<>() {

                    @Override
                    protected void updateItem(
                            Number item,
                            boolean empty
                    ) {

                        super.updateItem(item, empty);

                        setText(
                                empty || item == null
                                        ? null
                                        : formatter.apply(item)
                        );
                    }
                }
        );

        return column;
    }

    public static PieChart pieChart() {

        PieChart chart = new PieChart();

        chart.setAnimated(false);

        chart.setLabelsVisible(false);

        chart.setLegendVisible(true);

        chart.setPrefHeight(300);

        chart.setMinWidth(0);

        chart.getStyleClass().add(
                "report-chart"
        );

        return chart;
    }

    public static BarChart<String, Number> barChart(
            String xLabel,
            String yLabel
    ) {

        CategoryAxis xAxis =
                new CategoryAxis();

        xAxis.setLabel(xLabel);

        xAxis.setTickLabelRotation(-35);

        NumberAxis yAxis =
                new NumberAxis();

        yAxis.setLabel(yLabel);

        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setAnimated(false);

        chart.setPrefHeight(320);

        chart.setMinWidth(0);

        chart.getStyleClass().add(
                "report-chart"
        );

        return chart;
    }

    public static LineChart<String, Number> lineChart(
            String xLabel,
            String yLabel
    ) {

        CategoryAxis xAxis =
                new CategoryAxis();

        xAxis.setLabel(xLabel);

        xAxis.setTickLabelRotation(-45);

        NumberAxis yAxis =
                new NumberAxis();

        yAxis.setLabel(yLabel);

        yAxis.setForceZeroInRange(true);

        LineChart<String, Number> chart =
                new LineChart<>(xAxis, yAxis);

        chart.setAnimated(false);

        chart.setCreateSymbols(false);

        chart.setPrefHeight(320);

        chart.setMinWidth(0);

        chart.getStyleClass().add(
                "report-chart"
        );

        return chart;
    }

    public static void addPieData(
            PieChart chart,
            String name,
            Number value
    ) {

        if (value == null
                || value.doubleValue() <= 0) {

            return;
        }

        chart.getData().add(
                new PieChart.Data(
                        name,
                        value.doubleValue()
                )
        );
    }

    public static Button exportButton(
            String title,
            Runnable action
    ) {

        Button button = new Button(title);

        button.getStyleClass().add(
                "button-secondary"
        );

        button.setOnAction(
                event -> action.run()
        );

        return button;
    }

    public static FlowPane actions(
            Node... nodes
    ) {

        FlowPane pane = new FlowPane();

        pane.setHgap(8);
        pane.setVgap(8);

        pane.getChildren().addAll(nodes);

        return pane;
    }
}
