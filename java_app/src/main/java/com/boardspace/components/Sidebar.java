package com.boardspace.components;

import com.boardspace.config.AppConfig;
import com.boardspace.models.Page;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public final class Sidebar extends VBox {

    private final Map<Page, Button> buttons =
            new EnumMap<>(Page.class);

    private final Label connectionStatus;

    public Sidebar(Consumer<Page> onNavigate) {

        getStyleClass().add("sidebar");

        setPrefWidth(215);
        setMinWidth(215);
        setMaxWidth(215);

        setSpacing(5);

        Label logo = new Label("BS");
        logo.getStyleClass().add("sidebar-logo");

        Label brand = new Label("BoardSpace");
        brand.getStyleClass().add("sidebar-brand");

        HBox brandBox = new HBox(
                10,
                logo,
                brand
        );

        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.getStyleClass().add("brand-box");

        Label menuTitle = new Label("УПРАВЛЕНИЕ");
        menuTitle.getStyleClass().add("menu-caption");

        getChildren().addAll(
                brandBox,
                menuTitle
        );

        for (Page page : Page.values()) {

            Button button = createMenuButton(
                    page,
                    onNavigate
            );

            buttons.put(page, button);

            getChildren().add(button);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        connectionStatus = new Label(
                "● Проверка подключения"
        );

        connectionStatus.getStyleClass().add(
                "connection-pending"
        );

        Label version = new Label(
                "Версия " + AppConfig.APP_VERSION
        );

        version.getStyleClass().add(
                "sidebar-version"
        );

        VBox footer = new VBox(
                8,
                connectionStatus,
                version
        );

        footer.getStyleClass().add(
                "sidebar-footer"
        );

        getChildren().addAll(
                spacer,
                footer
        );

        setActivePage(Page.DASHBOARD);
    }

    private Button createMenuButton(
            Page page,
            Consumer<Page> onNavigate
    ) {

        Label icon = new Label(
                page.getIcon()
        );

        icon.getStyleClass().add("nav-icon");

        Button button = new Button(
                page.getTitle(),
                icon
        );

        button.getStyleClass().add(
                "nav-button"
        );

        button.setMaxWidth(Double.MAX_VALUE);

        button.setAlignment(
                Pos.CENTER_LEFT
        );

        button.setGraphicTextGap(12);

        button.setOnAction(
                event -> onNavigate.accept(page)
        );

        return button;
    }

    public void setActivePage(Page activePage) {

        buttons.forEach((page, button) -> {

            button.getStyleClass().remove(
                    "nav-button-active"
            );

            if (page == activePage) {

                button.getStyleClass().add(
                        "nav-button-active"
                );
            }
        });
    }

    public void setConnectionPending() {

        setConnectionStatus(
                "● Проверка подключения",
                "connection-pending"
        );
    }

    public void setConnectionOnline(boolean online) {

        setConnectionStatus(
                online
                        ? "● Сервер подключён"
                        : "● Сервер недоступен",
                online
                        ? "connection-online"
                        : "connection-offline"
        );
    }

    private void setConnectionStatus(
            String text,
            String style
    ) {

        connectionStatus.setText(text);

        connectionStatus.getStyleClass().removeAll(
                "connection-pending",
                "connection-online",
                "connection-offline"
        );

        connectionStatus.getStyleClass().add(
                style
        );
    }
}
