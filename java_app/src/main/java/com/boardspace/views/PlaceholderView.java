package com.boardspace.views;

import com.boardspace.models.Page;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public final class PlaceholderView extends VBox {

    public PlaceholderView(Page page) {

        getStyleClass().add("page-container");

        setSpacing(20);

        Label title = new Label(
                page.getTitle()
        );

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                page.getDescription()
        );

        description.getStyleClass().add(
                "page-description"
        );

        VBox heading = new VBox(
                6,
                title,
                description
        );

        Label icon = new Label(
                page.getIcon()
        );

        icon.getStyleClass().add(
                "placeholder-icon"
        );

        Label placeholderTitle = new Label(
                page.getTitle()
        );

        placeholderTitle.getStyleClass().add(
                "placeholder-title"
        );

        Label message = new Label(
                "Раздел подготовлен к подключению данных"
        );

        message.getStyleClass().add(
                "page-description"
        );

        message.setWrapText(true);

        VBox card = new VBox(
                15,
                icon,
                placeholderTitle,
                message
        );

        card.setAlignment(Pos.CENTER);

        card.getStyleClass().add(
                "content-card"
        );

        card.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        VBox.setVgrow(
                card,
                Priority.ALWAYS
        );

        getChildren().addAll(
                heading,
                card
        );
    }
}
