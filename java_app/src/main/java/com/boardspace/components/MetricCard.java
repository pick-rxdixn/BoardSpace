package com.boardspace.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class MetricCard extends VBox {

    private final Label valueLabel;

    public MetricCard(
            String title,
            String value,
            String icon,
            String description
    ) {

        getStyleClass().add("metric-card");

        setSpacing(10);
        setMaxWidth(Double.MAX_VALUE);

        Label titleLabel = new Label(title);

        titleLabel.getStyleClass().add(
                "metric-title"
        );

        Label iconLabel = new Label(icon);

        iconLabel.getStyleClass().add(
                "metric-icon"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox header = new HBox(
                8,
                titleLabel,
                spacer,
                iconLabel
        );

        header.setAlignment(Pos.CENTER_LEFT);

        valueLabel = new Label(value);

        valueLabel.getStyleClass().add(
                "metric-value"
        );

        Label descriptionLabel =
                new Label(description);

        descriptionLabel.getStyleClass().add(
                "metric-description"
        );

        descriptionLabel.setWrapText(true);

        getChildren().addAll(
                header,
                valueLabel,
                descriptionLabel
        );
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }
}

