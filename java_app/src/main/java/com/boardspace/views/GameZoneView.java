
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.GameTableCard;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.TableDialog;
import com.boardspace.models.GameTable;
import com.boardspace.services.TableService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;
import java.util.Comparator;

public final class GameZoneView extends ScrollPane {

    private final TableService service;

    private final VBox content =
            new VBox(16);

    private final GridPane tablesGrid =
            new GridPane();

    private final Label status =
            new Label();

    private final ComboBox<String> filter =
            new ComboBox<>();

    private final MetricCard totalMetric =
            new MetricCard(
                    "Всего столов", "—", "▣",
                    "Игровая зона"
            );

    private final MetricCard availableMetric =
            new MetricCard(
                    "Свободно", "—", "✓",
                    "Доступно для посещения"
            );

    private final MetricCard occupiedMetric =
            new MetricCard(
                    "Занято", "—", "◷",
                    "Активные игровые сессии"
            );

    private final MetricCard reservedMetric =
            new MetricCard(
                    "Забронировано", "—", "▧",
                    "Текущие бронирования"
            );

    private List<GameTable> tables = List.of();

    private boolean busy;

    private int renderedColumns = 0;

    public GameZoneView(ApiClient apiClient) {

        service = new TableService(apiClient);

        getStyleClass().add("game-zone-scroll");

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

        content.setAlignment(Pos.TOP_LEFT);

        content.setMaxWidth(Double.MAX_VALUE);

        content.getChildren().addAll(
                createHeading(),
                createMetrics(),
                createFilters(),
                createTablesGrid(),
                status
        );

        setContent(content);

        viewportBoundsProperty().addListener(
                (obs, oldBounds, newBounds) -> {

                    int columns = calculateColumns();

                    if (columns != renderedColumns) {
                        renderTables();
                    }
                }
        );

        loadTables();
    }

    private HBox createHeading() {

        Label title = new Label("Игровая зона");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Состояние и доступность игровых столов"
        );

        description.getStyleClass().add(
                "page-description"
        );

        VBox heading = new VBox(
                6, title, description
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button refresh = new Button("Обновить");

        refresh.getStyleClass().add(
                "button-primary"
        );

        refresh.setOnAction(
                event -> loadTables()
        );

        HBox row = new HBox(
                12, heading, spacer, refresh
        );

        row.setAlignment(Pos.CENTER_LEFT);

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

            grid.getColumnConstraints().add(column);
        }

        grid.add(totalMetric, 0, 0);
        grid.add(availableMetric, 1, 0);
        grid.add(occupiedMetric, 0, 1);
        grid.add(reservedMetric, 1, 1);

        return grid;
    }

    private HBox createFilters() {

        filter.getItems().addAll(
                "Все столы",
                "Свободные",
                "Занятые",
                "Забронированные",
                "Недоступные"
        );

        filter.setValue("Все столы");

        filter.setOnAction(
                event -> renderTables()
        );

        HBox row = new HBox(
                12,
                new Label("Состояние:"),
                filter
        );

        row.setAlignment(Pos.CENTER_LEFT);

        row.getStyleClass().add(
                "filter-panel"
        );

        return row;
    }

    private GridPane createTablesGrid() {

        tablesGrid.setHgap(16);
        tablesGrid.setVgap(16);

        tablesGrid.setAlignment(Pos.TOP_LEFT);

        tablesGrid.setMaxWidth(
                Double.MAX_VALUE
        );

        return tablesGrid;
    }

    private void loadTables() {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                service::getTables,

                result -> {

                    tables = result;

                    updateMetrics();
                    renderTables();

                    setBusy(false);

                    status.setText(
                            "Данные игровой зоны обновлены"
                    );
                },

                this::showError
        );
    }

    private void updateMetrics() {

        totalMetric.setValue(
                String.valueOf(tables.size())
        );

        availableMetric.setValue(
                String.valueOf(
                        countStatus("available")
                )
        );

        occupiedMetric.setValue(
                String.valueOf(
                        countStatus("occupied")
                )
        );

        reservedMetric.setValue(
                String.valueOf(
                        countStatus("reserved")
                )
        );
    }

    private long countStatus(String value) {

        return tables.stream()

                .filter(table ->
                        value.equals(table.status())
                )

                .count();
    }

    private List<GameTable> getFilteredTables() {

        String selected = filter.getValue();

        String requiredStatus = switch (
                selected == null
                        ? "Все столы"
                        : selected
        ) {

            case "Свободные" -> "available";

            case "Занятые" -> "occupied";

            case "Забронированные" -> "reserved";

            case "Недоступные" -> "unavailable";

            default -> null;
        };

        return tables.stream()

                .filter(table ->
                        requiredStatus == null
                                || requiredStatus.equals(
                                        table.status()
                                )
                )

                .sorted(
                        Comparator.comparingInt(
                                GameTable::tableNumber
                        )
                )

                .toList();
    }

    private int calculateColumns() {

        double width =
                getViewportBounds().getWidth()
                        - content.getInsets().getLeft()
                        - content.getInsets().getRight();

        if (width <= 0) {
            return 2;
        }

        if (width >= 1100) {
            return 3;
        }

        if (width >= 600) {
            return 2;
        }

        return 1;
    }

    private void renderTables() {

        tablesGrid.getChildren().clear();

        tablesGrid.getColumnConstraints().clear();

        List<GameTable> visible =
                getFilteredTables();

        int columns = calculateColumns();

        renderedColumns = columns;

        for (int i = 0; i < columns; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(
                    100.0 / columns
            );

            column.setHgrow(
                    Priority.ALWAYS
            );

            column.setFillWidth(true);

            tablesGrid.getColumnConstraints()
                    .add(column);
        }

        if (visible.isEmpty()) {

            Label empty = new Label(
                    "Нет столов с выбранным статусом"
            );

            empty.getStyleClass().add(
                    "page-description"
            );

            tablesGrid.add(
                    empty,
                    0,
                    0,
                    columns,
                    1
            );

            return;
        }

        for (int i = 0; i < visible.size(); i++) {

            GameTable table = visible.get(i);

            GameTableCard card =
                    new GameTableCard(
                            table,
                            () -> showDetails(table)
                    );

            card.setMaxWidth(
                    Double.MAX_VALUE
            );

            GridPane.setHgrow(
                    card,
                    Priority.ALWAYS
            );

            tablesGrid.add(
                    card,
                    i % columns,
                    i / columns
            );
        }
    }

    private void showDetails(GameTable table) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getTable(table.id()),

                result -> {

                    setBusy(false);

                    new TableDialog(result)
                            .showAndWait();
                },

                this::showError
        );
    }

    private void setBusy(boolean value) {

        busy = value;

        content.setDisable(value);

        status.setText(
                value
                        ? "Загрузка данных..."
                        : ""
        );
    }

    private void showError(Throwable error) {

        setBusy(false);

        status.setText(
                "Не удалось загрузить данные"
        );

        AlertUtils.error(error);
    }
}
