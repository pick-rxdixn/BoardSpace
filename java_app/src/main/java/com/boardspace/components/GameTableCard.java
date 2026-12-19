
package com.boardspace.components;

import com.boardspace.models.GameTable;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.text.NumberFormat;
import java.util.Locale;

public final class GameTableCard extends VBox {

    private final GameTable table;

    private final NumberFormat money =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public GameTableCard(
            GameTable table,
            Runnable onDetails
    ) {

        this.table = table;

        getStyleClass().add("game-table-card");

        setSpacing(14);
        setMaxWidth(Double.MAX_VALUE);

        getChildren().addAll(
                createHeader(),
                createVisualization(),
                createInformation(),
                createDescription(),
                createDetailsButton(onDetails)
        );
    }

    private HBox createHeader() {

        Label title = new Label(
                "Стол №" + table.tableNumber()
        );

        title.getStyleClass().add(
                "game-table-title"
        );

        Label capacity = new Label(
                table.capacity() + " мест"
        );

        capacity.getStyleClass().add(
                "game-table-caption"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(
                10, title, spacer, capacity
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private VBox createVisualization() {

        String color = getStatusColor();

        Pane drawing = new Pane();

        drawing.setPrefSize(160, 110);
        drawing.setMinSize(160, 110);
        drawing.setMaxSize(160, 110);

        Rectangle tabletop = new Rectangle(
                25, 30, 110, 50
        );

        tabletop.setArcWidth(16);
        tabletop.setArcHeight(16);

        tabletop.setFill(
                Color.web(color, 0.22)
        );

        tabletop.setStroke(
                Color.web(color)
        );

        tabletop.setStrokeWidth(1.5);

        drawing.getChildren().add(tabletop);

        int topCount = (table.capacity() + 1) / 2;
        int bottomCount = table.capacity() / 2;

        addChairs(drawing, topCount, 10, color);
        addChairs(drawing, bottomCount, 87, color);

        Label status = new Label(
                table.getStatusLabel()
        );

        status.setStyle(
                "-fx-text-fill: " + color + ";"
                        + "-fx-font-weight: bold;"
                        + "-fx-font-size: 13px;"
        );

        VBox content = new VBox(
                5, drawing, status
        );

        content.setAlignment(Pos.CENTER);

        content.setStyle(
                "-fx-background-color: "
                        + getStatusBackground() + ";"
                        + "-fx-background-radius: 10px;"
                        + "-fx-padding: 12px;"
        );

        return content;
    }

    private void addChairs(
            Pane pane,
            int count,
            double y,
            String color
    ) {

        if (count <= 0) {
            return;
        }

        double step = 110.0 / count;
        double width = Math.min(20, step - 4);

        if (width <= 0) {
            return;
        }

        for (int i = 0; i < count; i++) {

            double x = 25
                    + step * i
                    + (step - width) / 2;

            Rectangle chair = new Rectangle(
                    x, y, width, 13
            );

            chair.setArcWidth(7);
            chair.setArcHeight(7);

            chair.setFill(
                    Color.web(color, 0.85)
            );

            pane.getChildren().add(chair);
        }
    }

    private HBox createInformation() {

        Label caption = new Label(
                "Стоимость часа"
        );

        caption.getStyleClass().add(
                "game-table-caption"
        );

        Label rate = new Label(
                money.format(table.hourlyRate())
        );

        rate.getStyleClass().add(
                "game-table-rate"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(
                8, caption, spacer, rate
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private Label createDescription() {

        String description = table.description();

        Label label = new Label(
                description == null
                        || description.isBlank()
                        ? "Игровой стол"
                        : description
        );

        label.setWrapText(true);
        label.setMinHeight(36);

        label.getStyleClass().add(
                "game-table-caption"
        );

        return label;
    }

    private Button createDetailsButton(
            Runnable onDetails
    ) {

        Button button = new Button("Подробнее");

        button.getStyleClass().add(
                "button-secondary"
        );

        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(
                event -> onDetails.run()
        );

        return button;
    }

    private String getStatusColor() {

        if (table.status() == null) {
            return "#64748B";
        }

        return switch (table.status()) {
            case "available" -> "#168568";
            case "occupied" -> "#B77916";
            case "reserved" -> "#2563EB";
            default -> "#64748B";
        };
    }

    private String getStatusBackground() {

        if (table.status() == null) {
            return "#F1F5F9";
        }

        return switch (table.status()) {
            case "available" -> "#E7F4EE";
            case "occupied" -> "#FFF2DE";
            case "reserved" -> "#EAF2FF";
            default -> "#F1F5F9";
        };
    }
}
