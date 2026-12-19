
package com.boardspace.dialogs;

import com.boardspace.models.GameSession;
import com.boardspace.services.SessionService;
import com.boardspace.utils.AsyncExecutor;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class SessionFinishDialog
        extends Dialog<Boolean> {

    private final GameSession session;

    private final SessionService service;

    private final Label timerLabel =
            new Label();

    private final Label costLabel =
            new Label();

    private final Label serverCostLabel =
            new Label("—");

    private final Label calculationStatus =
            new Label();

    private final Button refreshButton =
            new Button("Обновить расчёт");

    private final CheckBox confirmCheckBox =
            new CheckBox(
                    "Подтверждаю завершение посещения"
            );

    private final ButtonType finishButtonType =
            new ButtonType(
                    "Завершить сессию",
                    ButtonBar.ButtonData.OK_DONE
            );

    private final Timeline timeline;

    private boolean loading;

    private boolean serverCostLoaded;

    private boolean sessionActive;

    public SessionFinishDialog(
            SessionService service,
            GameSession session
    ) {

        this.service = service;
        this.session = session;

        sessionActive = session.isActive();

        setTitle(
                "Завершение игровой сессии"
        );

        setHeaderText(
                "Расчёт стоимости посещения"
        );

        setResizable(true);

        getDialogPane().setPrefWidth(560);
        getDialogPane().setPrefHeight(620);

        getDialogPane().getButtonTypes().addAll(
                finishButtonType,
                ButtonType.CANCEL
        );

        getDialogPane().setContent(
                createContent()
        );

        Node finishButton = getDialogPane()
                .lookupButton(finishButtonType);

        finishButton.getStyleClass().add(
                "button-primary"
        );

        confirmCheckBox.selectedProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateFinishButton()
                );

        setResultConverter(
                button -> button == finishButtonType
        );

        timeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(1),
                        event -> updateLiveValues()
                )
        );

        timeline.setCycleCount(
                Timeline.INDEFINITE
        );

        setOnShown(
                event -> {

                    updateLiveValues();

                    if (sessionActive) {

                        timeline.play();

                        loadServerCost();
                    }
                }
        );

        setOnHidden(
                event -> timeline.stop()
        );

        updateLiveValues();

        updateFinishButton();
    }

    private ScrollPane createContent() {

        Label tableTitle = new Label(
                session.getTableLabel()
        );

        tableTitle.getStyleClass().add(
                "session-card-title"
        );

        Label sessionNumber = new Label(
                "Сессия №" + session.id()
        );

        sessionNumber.getStyleClass().add(
                "session-card-caption"
        );

        Label sessionStatus = new Label(
                session.getStatusLabel()
        );

        sessionStatus.getStyleClass().add(
                "session-card-status"
        );

        VBox titleBox = new VBox(
                4,
                tableTitle,
                sessionNumber
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox header = new HBox(
                12,
                titleBox,
                spacer,
                sessionStatus
        );

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        GridPane information =
                createInformation();

        VBox timerPanel =
                createTimerPanel();

        VBox costPanel =
                createCostPanel();

        VBox serverPanel =
                createServerPanel();

        Label warning = new Label(
                "После завершения сессии стол "
                + "освободится, а итоговая стоимость "
                + "будет сохранена в истории посещений."
        );

        warning.setWrapText(true);

        warning.setMaxWidth(
                Double.MAX_VALUE
        );

        warning.setPadding(
                new Insets(12)
        );

        warning.setStyle(
                "-fx-background-color: #FFFBEB;"
                + "-fx-background-radius: 8px;"
                + "-fx-border-color: #FDE68A;"
                + "-fx-border-radius: 8px;"
                + "-fx-text-fill: #92400E;"
        );

        confirmCheckBox.setWrapText(true);

        VBox content = new VBox(
                16,
                header,
                new Separator(),
                information,
                new Separator(),
                timerPanel,
                costPanel,
                serverPanel,
                warning,
                confirmCheckBox
        );

        content.setPadding(
                new Insets(16)
        );

        ScrollPane scrollPane =
                new ScrollPane(content);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scrollPane.setStyle(
                "-fx-background-color: transparent;"
        );

        return scrollPane;
    }

    private GridPane createInformation() {

        GridPane grid = new GridPane();

        grid.setHgap(20);
        grid.setVgap(12);

        ColumnConstraints labels =
                new ColumnConstraints();

        labels.setMinWidth(145);

        ColumnConstraints values =
                new ColumnConstraints();

        values.setHgrow(
                Priority.ALWAYS
        );

        grid.getColumnConstraints().addAll(
                labels,
                values
        );

        addInformationRow(
                grid,
                0,
                "Клиент",
                session.getCustomerLabel()
        );

        addInformationRow(
                grid,
                1,
                "Количество гостей",
                String.valueOf(
                        session.guestCount()
                )
        );

        addInformationRow(
                grid,
                2,
                "Начало посещения",
                session.getFormattedStart()
        );

        addInformationRow(
                grid,
                3,
                "Тип посещения",
                session.getSourceLabel()
        );

        addInformationRow(
                grid,
                4,
                "Тариф",
                formatMoney(
                        session.hourlyRate()
                ) + " / час"
        );

        return grid;
    }

    private void addInformationRow(
            GridPane grid,
            int row,
            String title,
            String value
    ) {

        Label titleLabel =
                new Label(title);

        titleLabel.setStyle(
                "-fx-text-fill: #64748B;"
        );

        Label valueLabel =
                new Label(value);

        valueLabel.setWrapText(true);

        valueLabel.setStyle(
                "-fx-text-fill: #334155;"
                + "-fx-font-weight: bold;"
        );

        grid.addRow(
                row,
                titleLabel,
                valueLabel
        );
    }

    private VBox createTimerPanel() {

        Label caption = new Label(
                "Продолжительность посещения"
        );

        caption.getStyleClass().add(
                "session-card-caption"
        );

        timerLabel.getStyleClass().add(
                "session-card-timer"
        );

        return new VBox(
                6,
                caption,
                timerLabel
        );
    }

    private VBox createCostPanel() {

        Label caption = new Label(
                "Предварительная сумма к оплате"
        );

        caption.setStyle(
                "-fx-text-fill: #065F46;"
        );

        costLabel.setStyle(
                "-fx-font-size: 32px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        Label description = new Label(
                "Стоимость обновляется автоматически."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #64748B;"
        );

        VBox panel = new VBox(
                6,
                caption,
                costLabel,
                description
        );

        panel.setPadding(
                new Insets(18)
        );

        panel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-color: #A7F3D0;"
                + "-fx-border-radius: 10px;"
        );

        return panel;
    }

    private VBox createServerPanel() {

        Label title = new Label(
                "Последний расчёт сервера"
        );

        title.setStyle(
                "-fx-text-fill: #64748B;"
        );

        serverCostLabel.setStyle(
                "-fx-font-size: 20px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        VBox costBox = new VBox(
                4,
                title,
                serverCostLabel
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadServerCost()
        );

        HBox row = new HBox(
                12,
                costBox,
                spacer,
                refreshButton
        );

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        calculationStatus.setWrapText(true);

        calculationStatus.setStyle(
                "-fx-text-fill: #64748B;"
        );

        VBox panel = new VBox(
                8,
                row,
                calculationStatus
        );

        panel.setPadding(
                new Insets(14)
        );

        panel.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 8px;"
                + "-fx-border-color: #E2E8F0;"
                + "-fx-border-radius: 8px;"
        );

        return panel;
    }

    private void updateLiveValues() {

        timerLabel.setText(
                session.getDurationLabel()
        );

        costLabel.setText(
                session.getFormattedCost()
        );
    }

    private void loadServerCost() {

        if (loading || !sessionActive) {
            return;
        }

        loading = true;

        serverCostLoaded = false;

        refreshButton.setDisable(true);

        calculationStatus.setText(
                "Получение актуальной стоимости..."
        );

        updateFinishButton();

        AsyncExecutor.execute(

                () -> service.getCurrentCost(
                        session.id()
                ),

                data -> {

                    loading = false;

                    if (!isShowing()) {
                        return;
                    }

                    try {

                        String status = data
                                .path("status")
                                .asText();

                        sessionActive =
                                "active".equals(status);

                        if (!sessionActive) {

                            timeline.stop();

                            timerLabel.setText("—");

                            costLabel.setText("—");

                            serverCostLabel.setText("—");

                            calculationStatus.setText(
                                    "Сессия уже не активна. "
                                    + "Закройте окно и "
                                    + "обновите страницу."
                            );

                            updateFinishButton();

                            return;
                        }

                        if (!data.hasNonNull(
                                "current_cost"
                        )) {

                            throw new IllegalStateException(
                                    "Сервер не вернул стоимость."
                            );
                        }

                        BigDecimal cost =
                                new BigDecimal(
                                        data.path("current_cost")
                                                .asText()
                                );

                        serverCostLabel.setText(
                                formatMoney(cost)
                        );

                        serverCostLoaded = true;

                        calculationStatus.setText(
                                "Расчёт получен. "
                                + "Итоговая сумма будет "
                                + "определена при завершении."
                        );

                    } catch (Exception error) {

                        serverCostLoaded = false;

                        serverCostLabel.setText("—");

                        calculationStatus.setText(
                                "Ошибка обработки ответа: "
                                + error.getMessage()
                        );
                    }

                    refreshButton.setDisable(
                            !sessionActive
                    );

                    updateFinishButton();
                },

                error -> {

                    loading = false;

                    if (!isShowing()) {
                        return;
                    }

                    serverCostLoaded = false;

                    refreshButton.setDisable(false);

                    serverCostLabel.setText("—");

                    calculationStatus.setText(
                            "Не удалось получить стоимость. "
                            + "Повторите запрос."
                    );

                    updateFinishButton();
                }
        );
    }

    private void updateFinishButton() {

        Node finishButton = getDialogPane()
                .lookupButton(finishButtonType);

        finishButton.setDisable(

                loading

                || !sessionActive

                || !serverCostLoaded

                || !confirmCheckBox.isSelected()
        );
    }

    private String formatMoney(
            BigDecimal value
    ) {

        if (value == null) {
            return "—";
        }

        return value.setScale(
                        2,
                        RoundingMode.HALF_UP
                )

                .toPlainString()

                .replace(".", ",")

                + " ₽";
    }
}
