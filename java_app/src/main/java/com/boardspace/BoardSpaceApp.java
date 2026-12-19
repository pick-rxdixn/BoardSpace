package com.boardspace;

import com.boardspace.api.ApiClient;
import com.boardspace.config.AppConfig;
import com.boardspace.views.MainView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class BoardSpaceApp extends Application {

    private final ApiClient apiClient =
            new ApiClient();

    @Override
    public void start(Stage stage) {

        MainView root = new MainView(
                apiClient
        );

        Scene scene = new Scene(
                root,
                AppConfig.WINDOW_WIDTH,
                AppConfig.WINDOW_HEIGHT
        );

        scene.getStylesheets().add(
                getClass()
                        .getResource("/styles/main.css")
                        .toExternalForm()
        );

        stage.setTitle(
                AppConfig.APP_NAME
                        + " — Управление магазином"
        );

        stage.setMinWidth(
                AppConfig.MIN_WINDOW_WIDTH
        );

        stage.setMinHeight(
                AppConfig.MIN_WINDOW_HEIGHT
        );

        stage.setResizable(true);
        stage.setMaximized(false);
        stage.setFullScreen(false);

        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }
}
