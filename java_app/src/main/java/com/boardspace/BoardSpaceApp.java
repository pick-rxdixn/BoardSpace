package com.boardspace;

import com.boardspace.api.ApiClient;
import com.boardspace.api.ApiException;
import com.boardspace.config.AppConfig;
import com.boardspace.services.SystemService;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BoardSpaceApp extends Application {

    private final ApiClient apiClient =
            new ApiClient();

    private final SystemService systemService =
            new SystemService(apiClient);

    private Label statusLabel;
    private Label detailsLabel;
    private Button retryButton;

    @Override
    public void start(Stage stage) {

        Label logo = new Label("BS");
        logo.getStyleClass().add("app-logo");

        Label title = new Label(AppConfig.APP_NAME);
        title.getStyleClass().add("welcome-title");

        Label subtitle = new Label(
                "Система управления магазином настольных игр"
        );

        subtitle.getStyleClass().add("welcome-subtitle");

        statusLabel = new Label(
                "Проверка подключения..."
        );

        statusLabel.getStyleClass().add(
                "status-pending"
        );

        detailsLabel = new Label(
                AppConfig.API_BASE_URL
        );

        detailsLabel.getStyleClass().add(
                "version-label"
        );

        detailsLabel.setWrapText(true);
        detailsLabel.setMaxWidth(600);

        retryButton = new Button(
                "Проверить подключение"
        );

        retryButton.getStyleClass().add(
                "button-secondary"
        );

        retryButton.setOnAction(
                event -> checkConnection()
        );

        Label version = new Label(
                "Версия " + AppConfig.APP_VERSION
        );

        version.getStyleClass().add(
                "version-label"
        );

        VBox root = new VBox(
                20,
                logo,
                title,
                subtitle,
                statusLabel,
                detailsLabel,
                retryButton,
                version
        );

        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(40));

        root.getStyleClass().add("welcome-root");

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

        checkConnection();
    }

    private void checkConnection() {

        setStatus(
                "Проверка подключения...",
                "status-pending"
        );

        detailsLabel.setText(
                AppConfig.API_BASE_URL
        );

        retryButton.setDisable(true);

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() {

                return systemService.checkConnection();
            }
        };

        task.setOnSucceeded(event -> {

            retryButton.setDisable(false);

            if (Boolean.TRUE.equals(task.getValue())) {

                setStatus(
                        "Сервер подключён",
                        "status-online"
                );

                detailsLabel.setText(
                        "Python API и PostgreSQL доступны"
                );

            } else {

                setStatus(
                        "Ошибка подключения",
                        "status-offline"
                );

                detailsLabel.setText(
                        "Получен неожиданный ответ сервера"
                );
            }
        });

        task.setOnFailed(event -> {

            retryButton.setDisable(false);

            setStatus(
                    "Ошибка подключения",
                    "status-offline"
            );

            Throwable error = task.getException();

            if (error instanceof ApiException apiError
                    && apiError.getStatusCode() != 0) {

                detailsLabel.setText(
                        "HTTP "
                                + apiError.getStatusCode()
                                + ": "
                                + apiError.getMessage()
                );

            } else {

                detailsLabel.setText(
                        "Проверьте запуск Python-сервера "
                                + "и доступность API"
                );
            }
        });

        Thread thread = new Thread(
                task,
                "boardspace-connection-check"
        );

        thread.setDaemon(true);
        thread.start();
    }

    private void setStatus(
            String text,
            String style
    ) {

        statusLabel.setText(text);

        statusLabel.getStyleClass().removeAll(
                "status-pending",
                "status-online",
                "status-offline"
        );

        statusLabel.getStyleClass().add(style);
    }
}