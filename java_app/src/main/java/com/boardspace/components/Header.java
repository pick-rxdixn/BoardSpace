package com.boardspace.components;

import com.boardspace.models.Page;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

public final class Header extends HBox {

    private final Label breadcrumb;
    private final Button refreshButton;

    public Header(Runnable onRefresh) {

        getStyleClass().add("header");

        setAlignment(Pos.CENTER_LEFT);
        setSpacing(15);

        breadcrumb = new Label(
                "BoardSpace / Главная"
        );

        breadcrumb.getStyleClass().add(
                "breadcrumb"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        refreshButton = new Button(
                "↻ Обновить"
        );

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setTooltip(
                new Tooltip(
                        "Обновить текущий раздел"
                )
        );

        refreshButton.setOnAction(
                event -> onRefresh.run()
        );

        Label administrator = new Label(
                "Администратор"
        );

        administrator.getStyleClass().add(
                "administrator-label"
        );

        getChildren().addAll(
                breadcrumb,
                spacer,
                refreshButton,
                administrator
        );
    }

    public void setPage(Page page) {

        breadcrumb.setText(
                "BoardSpace / " + page.getTitle()
        );
    }

    public void setRefreshing(boolean refreshing) {

        refreshButton.setDisable(refreshing);

        refreshButton.setText(
                refreshing
                        ? "Обновление..."
                        : "↻ Обновить"
        );
    }
}
