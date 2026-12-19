
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.config.AppConfig;
import com.boardspace.models.ConnectionCheckResult;
import com.boardspace.models.SystemInformation;
import com.boardspace.services.SystemService;
import com.boardspace.utils.AsyncExecutor;

import javafx.geometry.Pos;

import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;

import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.layout.FlowPane;

public final class SettingsView extends ScrollPane {

    private final SystemService systemService;

    private final SystemInformation systemInformation;

    private final VBox content =
            new VBox(16);

    private final Label connectionStatus =
            new Label("Не проверено");

    private final Label responseTime =
            new Label("—");

    private final Label checkedAt =
            new Label("—");

    private final Label connectionMessage =
            new Label(
                    "Выполните проверку подключения."
            );

    private final Button checkButton =
            new Button(
                    "Проверить подключение"
            );

    private final Button copyButton =
            new Button(
                    "Скопировать диагностику"
            );

    private ConnectionCheckResult lastResult;

    private boolean busy;

    public SettingsView(
            ApiClient apiClient
    ) {

        systemService =
                new SystemService(apiClient);

        systemInformation =
                SystemInformation.current();

        configurePage();

        content.getChildren().addAll(

                createHeading(),

                createAboutPanel(),

                createConnectionPanel(),

                createConfigurationPanel(),

                createTechnologyPanel(),

                createSystemPanel(),

                createFooter()
        );

        setContent(content);

        checkConnection();
    }

    private void configurePage() {

        getStyleClass().add(
                "game-zone-scroll"
        );

        setFitToWidth(true);

        setFitToHeight(false);

        setPannable(true);

        setMinWidth(0);

        setMinHeight(0);

        setMaxWidth(Double.MAX_VALUE);

        setMaxHeight(Double.MAX_VALUE);

        setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        content.getStyleClass().add(
                "page-container"
        );

        content.setMinWidth(0);

        content.setMaxWidth(
                Double.MAX_VALUE
        );

        content.setAlignment(
                Pos.TOP_LEFT
        );
    }

    private VBox createHeading() {

        Label title =
                new Label("Настройки");

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(

                "Информация о приложении "
                + "и диагностика системы"
        );

        description.getStyleClass().add(
                "page-description"
        );

        description.setWrapText(true);

        return new VBox(
                5,
                title,
                description
        );
    }

    private VBox createAboutPanel() {

        Label logo = new Label("BS");

        logo.getStyleClass().add(
                "settings-logo"
        );

        logo.setAlignment(
                Pos.CENTER
        );

        Label appName = new Label(
                AppConfig.APP_NAME
        );

        appName.getStyleClass().add(
                "settings-app-name"
        );

        Label version = new Label(
                "Версия " + AppConfig.APP_VERSION
        );

        version.getStyleClass().add(
                "settings-muted"
        );

        VBox appInfo = new VBox(
                5,
                appName,
                version
        );

        HBox branding = new HBox(
                16,
                logo,
                appInfo
        );

        branding.setAlignment(
                Pos.CENTER_LEFT
        );

        Label description = new Label(

                "BoardSpace — информационная система "
                + "управления магазином настольных игр "
                + "с игровой зоной. Приложение объединяет "
                + "товарный учёт, работу с клиентами, "
                + "продажи, бронирования, игровые сессии "
                + "и аналитическую отчётность."
        );

        description.setWrapText(true);

        description.getStyleClass().add(
                "settings-description"
        );

        return panel(

                "О приложении",

                branding,

                description,

                new Separator(),

                infoRow(
                        "Тип приложения",
                        "Настольное приложение"
                ),

                infoRow(
                        "Архитектура",
                        "Клиент-серверная"
                ),

                infoRow(
                        "Назначение",
                        "Автоматизация магазина"
                ),

                infoRow(
                        "Тип проекта",
                        "Учебный проект"
                ),

                infoRow(
                        "Год разработки",
                        "2026"
                )
        );
    }

    private VBox createConnectionPanel() {

        connectionStatus.getStyleClass().add(
                "settings-connection-status"
        );

        setConnectionStyle(
                "settings-status-neutral"
        );

        Label addressLabel =
                new Label("Адрес REST API");

        addressLabel.getStyleClass().add(
                "settings-field-label"
        );

        TextField addressField =
                new TextField(
                        AppConfig.API_BASE_URL
                );

        addressField.setEditable(false);

        addressField.getStyleClass().add(
                "settings-address"
        );

        connectionMessage.setWrapText(true);

        connectionMessage.getStyleClass().add(
                "settings-muted"
        );

        checkButton.getStyleClass().add(
                "button-primary"
        );

        checkButton.setOnAction(
                event -> checkConnection()
        );

        copyButton.getStyleClass().add(
                "button-secondary"
        );

        copyButton.setDisable(true);

        copyButton.setOnAction(
                event -> copyDiagnostics()
        );

        FlowPane actions =
                new FlowPane();

        actions.setHgap(8);

        actions.setVgap(8);

        actions.getChildren().addAll(
                checkButton,
                copyButton
        );

        return panel(

                "Подключение к серверу",

                infoRow(
                        "Статус подключения",
                        connectionStatus
                ),

                addressLabel,

                addressField,

                infoRow(
                        "Время ответа",
                        responseTime
                ),

                infoRow(
                        "Последняя проверка",
                        checkedAt
                ),

                connectionMessage,

                actions
        );
    }

    private VBox createConfigurationPanel() {

        Label note = new Label(

                "Параметры определены в AppConfig.java. "
                + "Для их изменения необходимо "
                + "обновить конфигурацию и перезапустить "
                + "приложение после сборки."
        );

        note.setWrapText(true);

        note.getStyleClass().add(
                "settings-muted"
        );

        return panel(

                "Конфигурация приложения",

                infoRow(
                        "Тайм-аут подключения",
                        AppConfig.CONNECT_TIMEOUT
                                + " сек."
                ),

                infoRow(
                        "Тайм-аут запроса",
                        AppConfig.REQUEST_TIMEOUT
                                + " сек."
                ),

                infoRow(
                        "Начальный размер окна",

                        AppConfig.WINDOW_WIDTH

                        + " × "

                        + AppConfig.WINDOW_HEIGHT

                        + " px"
                ),

                infoRow(
                        "Минимальный размер окна",

                        AppConfig.MIN_WINDOW_WIDTH

                        + " × "

                        + AppConfig.MIN_WINDOW_HEIGHT

                        + " px"
                ),

                note
        );
    }

    private VBox createTechnologyPanel() {

        return panel(

                "Технологический стек",

                infoRow(
                        "Клиентское приложение",
                        "Java 21"
                ),

                infoRow(
                        "Графический интерфейс",
                        "JavaFX"
                ),

                infoRow(
                        "Серверная часть",
                        "Python"
                ),

                infoRow(
                        "Веб-фреймворк",
                        "FastAPI"
                ),

                infoRow(
                        "База данных",
                        "PostgreSQL"
                ),

                infoRow(
                        "Доступ к базе данных",
                        "Psycopg"
                ),

                infoRow(
                        "Взаимодействие компонентов",
                        "REST API / HTTP"
                ),

                infoRow(
                        "Формат обмена данными",
                        "JSON"
                ),

                infoRow(
                        "Обработка JSON",
                        "Jackson"
                ),

                infoRow(
                        "Система сборки",
                        "Apache Maven"
                ),

                infoRow(
                        "Контроль версий",
                        "Git"
                )
        );
    }

    private VBox createSystemPanel() {

        return panel(

                "Системная информация",

                infoRow(

                        "Операционная система",

                        systemInformation
                                .getOperatingSystemLabel()
                ),

                infoRow(

                        "Архитектура",

                        systemInformation.architecture()
                ),

                infoRow(

                        "Версия Java",

                        systemInformation.javaVersion()
                ),

                infoRow(

                        "Поставщик Java",

                        systemInformation.javaVendor()
                ),

                infoRow(

                        "Кодировка",

                        systemInformation.encoding()
                ),

                infoRow(

                        "Доступно процессоров",

                        systemInformation
                                .getProcessorsLabel()
                ),

                infoRow(

                        "Максимальная память JVM",

                        systemInformation
                                .getMaximumMemoryLabel()
                )
        );
    }

    private Label createFooter() {

        Label footer = new Label(

                AppConfig.APP_NAME

                + " · Версия "

                + AppConfig.APP_VERSION

                + " · Учебный проект · 2026"
        );

        footer.getStyleClass().add(
                "settings-footer"
        );

        footer.setWrapText(true);

        footer.setMaxWidth(
                Double.MAX_VALUE
        );

        footer.setAlignment(
                Pos.CENTER
        );

        return footer;
    }

    public void checkConnection() {

        if (busy) {

            return;
        }

        setBusy(true);

        connectionStatus.setText(
                "Проверка..."
        );

        responseTime.setText("—");

        connectionMessage.setText(
                "Выполняется запрос к серверу..."
        );

        setConnectionStyle(
                "settings-status-neutral"
        );

        AsyncExecutor.execute(

                systemService::diagnoseConnection,

                result -> {

                    updateConnectionResult(
                            result
                    );

                    setBusy(false);
                },

                error -> {

                    ConnectionCheckResult result =
                            ConnectionCheckResult.failure(

                                    0,

                                    error.getMessage() == null

                                            ? "Ошибка диагностики"

                                            : error.getMessage()
                            );

                    updateConnectionResult(
                            result
                    );

                    setBusy(false);
                }
        );
    }

    private void updateConnectionResult(
            ConnectionCheckResult result
    ) {

        lastResult = result;

        connectionStatus.setText(
                result.getStatusLabel()
        );

        responseTime.setText(
                result.getResponseTimeLabel()
        );

        checkedAt.setText(
                result.getFormattedCheckedAt()
        );

        connectionMessage.setText(
                result.message()
        );

        setConnectionStyle(

                result.connected()

                        ? "settings-status-online"

                        : "settings-status-offline"
        );
    }

    private void setConnectionStyle(
            String style
    ) {

        connectionStatus
                .getStyleClass()
                .removeAll(

                        "settings-status-neutral",

                        "settings-status-online",

                        "settings-status-offline"
                );

        connectionStatus
                .getStyleClass()
                .add(style);
    }

    private void setBusy(
            boolean value
    ) {

        busy = value;

        checkButton.setDisable(value);

        copyButton.setDisable(
                value || lastResult == null
        );

        checkButton.setText(

                value

                        ? "Проверка..."

                        : "Проверить подключение"
        );
    }

    private void copyDiagnostics() {

        if (lastResult == null) {

            return;
        }

        String diagnostics = String.join(

                System.lineSeparator(),

                "BoardSpace — диагностика системы",

                "",

                "Версия: "
                        + AppConfig.APP_VERSION,

                "API: "
                        + AppConfig.API_BASE_URL,

                "Статус: "
                        + lastResult.getStatusLabel(),

                "Время ответа: "
                        + lastResult.getResponseTimeLabel(),

                "Дата проверки: "
                        + lastResult.getFormattedCheckedAt(),

                "Сообщение: "
                        + lastResult.message(),

                "",

                "Операционная система: "
                        + systemInformation
                                .getOperatingSystemLabel(),

                "Архитектура: "
                        + systemInformation.architecture(),

                "Java: "
                        + systemInformation.javaVersion(),

                "Поставщик Java: "
                        + systemInformation.javaVendor(),

                "Кодировка: "
                        + systemInformation.encoding(),

                "Максимальная память JVM: "
                        + systemInformation
                                .getMaximumMemoryLabel()
        );

        ClipboardContent clipboardContent =
                new ClipboardContent();

        clipboardContent.putString(
                diagnostics
        );

        boolean copied = Clipboard
                .getSystemClipboard()
                .setContent(clipboardContent);

        copyButton.setText(

                copied

                        ? "Скопировано"

                        : "Не удалось скопировать"
        );
    }

    private VBox panel(

            String title,

            Node... nodes
    ) {

        Label heading = new Label(
                title
        );

        heading.getStyleClass().add(
                "settings-section-title"
        );

        VBox panel = new VBox(12);

        panel.getStyleClass().add(
                "settings-panel"
        );

        panel.setMinWidth(0);

        panel.setMaxWidth(
                Double.MAX_VALUE
        );

        panel.getChildren().add(
                heading
        );

        panel.getChildren().addAll(
                nodes
        );

        return panel;
    }

    private HBox infoRow(

            String title,

            String value
    ) {

        return infoRow(

                title,

                new Label(value)
        );
    }

    private HBox infoRow(

            String title,

            Label value
    ) {

        Label name = new Label(
                title
        );

        name.getStyleClass().add(
                "settings-row-name"
        );

        name.setWrapText(true);

        value.getStyleClass().add(
                "settings-row-value"
        );

        value.setWrapText(true);

        Region spacer = new Region();

        HBox.setHgrow(

                spacer,

                Priority.ALWAYS
        );

        HBox row = new HBox(

                12,

                name,

                spacer,

                value
        );

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.getStyleClass().add(
                "settings-info-row"
        );

        return row;
    }
}
