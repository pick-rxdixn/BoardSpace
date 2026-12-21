
package com.boardspace.components;

import com.boardspace.config.AppConfig;
import com.boardspace.models.Page;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.SVGPath;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public final class Sidebar extends VBox {

    private static final String FOREST = "#193B2C";
    private static final String IVORY = "#FFFCF6";
    private static final String SAND = "#EEDFC4";

    private final Map<Page, Button> buttons =
            new EnumMap<>(Page.class);

    private final Label connectionStatus;

    public Sidebar(Consumer<Page> onNavigate) {

        getStyleClass().add("sidebar");

        setPrefWidth(215);
        setMinWidth(215);
        setMaxWidth(215);
        setSpacing(4);

        getChildren().add(createBrand());

        Label menuTitle = new Label("УПРАВЛЕНИЕ");
        menuTitle.getStyleClass().add("menu-caption");

        getChildren().add(menuTitle);

        VBox navigation = new VBox(3);

        for (Page page : Page.values()) {

            if (page == Page.SETTINGS) {
                continue;
            }

            Button button = createMenuButton(
                    page,
                    onNavigate
            );

            buttons.put(page, button);
            navigation.getChildren().add(button);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        navigation.getChildren().addAll(
                spacer,
                createForestDecoration()
        );

        ScrollPane navigationScroll =
                new ScrollPane(navigation);

        navigationScroll.getStyleClass().add(
                "sidebar-scroll"
        );

        navigationScroll.setFitToWidth(true);
        navigationScroll.setFitToHeight(true);

        navigationScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        navigationScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        navigationScroll.setMinHeight(0);

        VBox.setVgrow(
                navigationScroll,
                Priority.ALWAYS
        );

        Button settingsButton = createMenuButton(
                Page.SETTINGS,
                onNavigate
        );

        buttons.put(Page.SETTINGS, settingsButton);

        connectionStatus = new Label(
                "● Проверка подключения"
        );

        connectionStatus.getStyleClass().add(
                "connection-pending"
        );

        connectionStatus.setWrapText(true);

        Label version = new Label(
                "BoardSpace · v" + AppConfig.APP_VERSION
        );

        version.getStyleClass().add(
                "sidebar-version"
        );

        VBox footer = new VBox(
                6,
                settingsButton,
                connectionStatus,
                version
        );

        footer.getStyleClass().add(
                "sidebar-footer"
        );

        getChildren().addAll(
                navigationScroll,
                footer
        );

        setActivePage(Page.DASHBOARD);
    }

    private HBox createBrand() {

        StackPane logo = new StackPane();

        logo.getStyleClass().add(
                "sidebar-logo"
        );

        logo.getChildren().add(
                createIcon(
                        "M12 2 L21 7 L21 17 L12 22 "
                        + "L3 17 L3 7 Z "
                        + "M3 7 L12 12 L21 7 "
                        + "M12 12 V22 "
                        + "M7 11 V12 "
                        + "M17 11 V12 "
                        + "M17 15 V16",
                        FOREST
                )
        );

        Label brand = new Label("BoardSpace");
        brand.getStyleClass().add("sidebar-brand");

        Label subtitle = new Label("BOARD GAME CLUB");
        subtitle.getStyleClass().add(
                "sidebar-brand-subtitle"
        );

        VBox brandText = new VBox(
                1,
                brand,
                subtitle
        );

        brandText.setAlignment(Pos.CENTER_LEFT);

        HBox brandBox = new HBox(
                9,
                logo,
                brandText
        );

        brandBox.setAlignment(Pos.CENTER_LEFT);
        brandBox.getStyleClass().add("brand-box");

        return brandBox;
    }

    private Button createMenuButton(
            Page page,
            Consumer<Page> onNavigate
    ) {

        SVGPath icon = createIcon(
                getIconPath(page),
                SAND
        );

        StackPane iconContainer =
                new StackPane(icon);

        iconContainer.setMinSize(23, 23);
        iconContainer.setPrefSize(23, 23);
        iconContainer.setMaxSize(23, 23);

        Button button = new Button(
                page.getTitle(),
                iconContainer
        );

        button.getStyleClass().add("nav-button");

        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(34);

        button.setAlignment(Pos.CENTER_LEFT);
        button.setGraphicTextGap(10);

        button.setOnAction(
                event -> onNavigate.accept(page)
        );

        return button;
    }

    private SVGPath createIcon(
            String content,
            String color
    ) {

        SVGPath icon = new SVGPath();

        icon.setContent(content);
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web(color));
        icon.setStrokeWidth(1.6);

        icon.setStrokeLineCap(
                javafx.scene.shape.StrokeLineCap.ROUND
        );

        icon.setStrokeLineJoin(
                javafx.scene.shape.StrokeLineJoin.ROUND
        );

        icon.setMouseTransparent(true);

        return icon;
    }

    private String getIconPath(Page page) {

        return switch (page) {

            case DASHBOARD ->
                    "M3 10 L12 3 L21 10 "
                    + "V21 H15 V14 H9 V21 H3 Z";

            case CATALOG ->
                    "M3 7 L12 2 L21 7 V17 "
                    + "L12 22 L3 17 Z "
                    + "M3 7 L12 12 L21 7 "
                    + "M12 12 V22 "
                    + "M7.5 4.5 L16.5 9.5";

            case CUSTOMERS ->
                    "M16 21 V18 "
                    + "C16 14 2 14 2 18 V21 "
                    + "M13 7 A4 4 0 1 1 5 7 "
                    + "A4 4 0 1 1 13 7 "
                    + "M17 3 C23 3 23 11 17 11 "
                    + "M19 15 C22 15 22 18 22 21";

            case CHECKOUT ->
                    "M2 3 H5 L8 15 H19 L22 6 H6 "
                    + "M10 20 A1.5 1.5 0 1 1 7 20 "
                    + "A1.5 1.5 0 1 1 10 20 "
                    + "M20 20 A1.5 1.5 0 1 1 17 20 "
                    + "A1.5 1.5 0 1 1 20 20";

            case SALES ->
                    "M5 3 H19 V22 L16 20 "
                    + "L12 22 L8 20 L5 22 Z "
                    + "M8 8 H16 M8 12 H16 M8 16 H13";

            case GAME_ZONE ->
                    "M3 7 H21 V16 H3 Z "
                    + "M6 16 V21 M18 16 V21 "
                    + "M8 3 H16 M8 3 V7 M16 3 V7";

            case BOOKINGS ->
                    "M3 5 H21 V22 H3 Z "
                    + "M7 2 V8 M17 2 V8 "
                    + "M3 10 H21 "
                    + "M8 16 L11 19 L17 13";

            case SESSIONS ->
                    "M22 12 A10 10 0 1 1 2 12 "
                    + "A10 10 0 1 1 22 12 "
                    + "M12 6 V12 L16 15";

            case PLAY_LIBRARY ->
                    "M3 3 H21 V21 H3 Z "
                    + "M7 7 V8 M17 7 V8 "
                    + "M12 11 V12 "
                    + "M7 16 V17 M17 16 V17";

            case REPORTS ->
                    "M3 3 V21 H22 "
                    + "M7 17 V12 H10 V17 Z "
                    + "M13 17 V8 H16 V17 Z "
                    + "M19 17 V4 H22 V17 Z";

            case SETTINGS ->
                    "M9 2 H15 L16 5 L19 5 "
                    + "L22 10 L20 12 L22 14 "
                    + "L19 19 L16 19 L15 22 H9 "
                    + "L8 19 H5 L2 14 L4 12 "
                    + "L2 10 L5 5 H8 Z "
                    + "M15 12 A3 3 0 1 1 9 12 "
                    + "A3 3 0 1 1 15 12";
        };
    }

    private Region createForestDecoration() {

        javafx.scene.layout.Pane landscape =
                new javafx.scene.layout.Pane();

        landscape.setMinHeight(64);
        landscape.setPrefHeight(64);
        landscape.setMaxHeight(64);
        landscape.setPrefWidth(189);

        landscape.setMouseTransparent(true);

        Circle moon = new Circle(
                145,
                15,
                8,
                Color.web("#C6A36B")
        );

        moon.setOpacity(0.65);

        Polygon mountains = new Polygon(
                0.0, 47.0,
                35.0, 20.0,
                63.0, 39.0,
                108.0, 8.0,
                150.0, 35.0,
                189.0, 17.0,
                189.0, 64.0,
                0.0, 64.0
        );

        mountains.setFill(
                Color.web("#365740")
        );

        Polygon hills = new Polygon(
                0.0, 54.0,
                40.0, 39.0,
                85.0, 54.0,
                136.0, 33.0,
                189.0, 50.0,
                189.0, 64.0,
                0.0, 64.0
        );

        hills.setFill(
                Color.web("#284D39")
        );

        landscape.getChildren().addAll(
                moon,
                mountains,
                hills
        );

        for (int i = 0; i < 8; i++) {

            double x = 10 + i * 24;
            double height = 22 + (i % 3) * 7;

            landscape.getChildren().add(
                    createTree(x, 64, height)
            );
        }

        return landscape;
    }

    private Polygon createTree(
            double x,
            double bottom,
            double height
    ) {

        Polygon tree = new Polygon(
                x, bottom - height,
                x - 7, bottom - height * 0.55,
                x - 3, bottom - height * 0.55,
                x - 10, bottom - height * 0.25,
                x - 4, bottom - height * 0.25,
                x - 12, bottom,
                x + 12, bottom,
                x + 4, bottom - height * 0.25,
                x + 10, bottom - height * 0.25,
                x + 3, bottom - height * 0.55,
                x + 7, bottom - height * 0.55
        );

        tree.setFill(Color.web(FOREST));

        return tree;
    }

    public void setActivePage(Page activePage) {

        buttons.forEach((page, button) -> {

            button.getStyleClass().remove(
                    "nav-button-active"
            );

            boolean active = page == activePage;

            if (active) {
                button.getStyleClass().add(
                        "nav-button-active"
                );
            }

            if (button.getGraphic()
                    instanceof StackPane container
                    && !container.getChildren().isEmpty()
                    && container.getChildren().get(0)
                    instanceof SVGPath icon) {

                icon.setStroke(
                        Color.web(active ? IVORY : SAND)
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

        connectionStatus.getStyleClass().add(style);
    }
}
