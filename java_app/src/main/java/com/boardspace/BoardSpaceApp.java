package com.boardspace;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BoardSpaceApp extends Application {

    public static final String APP_NAME = "BoardSpace";
    public static final String APP_VERSION = "1.0.0";

    @Override
    public void start(Stage stage) {

        Label logo = new Label("BS");
        logo.getStyleClass().add("app-logo");

        Label title = new Label(APP_NAME);
        title.getStyleClass().add("welcome-title");

        Label subtitle = new Label(
            "Система управления магазином настольных игр"
        );
        subtitle.getStyleClass().add("welcome-subtitle");

        Label status = new Label(
            "JavaFX успешно запущен"
        );
        status.getStyleClass().add("status-label");

        Label version = new Label(
            "Версия " + APP_VERSION
        );
        version.getStyleClass().add("version-label");

        VBox root = new VBox(
            20,
            logo,
            title,
            subtitle,
            status,
            version
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));
        root.getStyleClass().add("welcome-root");

        Scene scene = new Scene(
            root,
            1100,
            700
        );
        scene.getStylesheets().add(
            getClass()
                .getResource("/styles/main.css")
                .toExternalForm()
        );

        stage.setTitle(
            APP_NAME + " — Управление магазином"
        );

        stage.setMinWidth(900);
        stage.setMinHeight(600);

        stage.setResizable(true);
        stage.setMaximized(false);
        stage.setFullScreen(false);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();

    }
}
