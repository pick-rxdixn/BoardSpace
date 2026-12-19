
package com.boardspace.components;

import com.boardspace.models.GameSession;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.math.RoundingMode;

public final class SessionCard extends VBox {

    private final GameSession session;

    private final Label timerLabel =
            new Label();

    private final Label costLabel =
            new Label();

    private final Timeline timeline;

    public SessionCard(
            GameSession session,
            Runnable onDetails,
            Runnable onFinish
    ) {

        this.session = session;

        getStyleClass().add(
                "session-card"
        );

        setSpacing(14);

        setAlignment(
                Pos.TOP_LEFT
        );

        setMaxWidth(
                Double.MAX_VALUE
        );

        getChildren().addAll(
                createHeader(),
                createInformation(),
                new Separator(),
                createTimer(),
                createCost(),
                new Separator(),
                createActions(
                        onDetails,
                        onFinish
                )
        );

        timeline = new Timeline(
                new KeyFrame(
                        Duration.seconds(1),
                        event -> updateValues()
                )
        );

        timeline.setCycleCount(
                Timeline.INDEFINITE
        );

        sceneProperty().addListener(
                (obs, oldScene, newScene) -> {

                    if (newScene == null) {

                        timeline.stop();

                    } else {

                        updateValues();

                        if (session.isActive()) {
                            timeline.play();
                        }
                    }
                }
        );

        updateValues();

        if (getScene() != null
                && session.isActive()) {

            timeline.play();
        }
    }

    private HBox createHeader() {

        Label title = new Label(
                session.getTableLabel()
        );

        title.getStyleClass().add(
                "session-card-title"
        );

        Label status = new Label(
                "● Активна"
        );

        status.getStyleClass().add(
                "session-card-status"
        );

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox header = new HBox(
                10,
                title,
                spacer,
                status
        );

        header.setAlignment(
                Pos.CENTER_LEFT
        );

        return header;
    }

    private VBox createInformation() {

        Label customer = new Label(
                session.getCustomerLabel()
        );

        customer.getStyleClass().add(
                "session-card-customer"
        );

        customer.setWrapText(true);

        Label guests = new Label(
                "Количество гостей: "
                + session.guestCount()
                + " из "
                + session.capacity()
        );

        Label rate = new Label(
                "Тариф: "
                + session.hourlyRate()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP
                        )
                        .toPlainString()
                        .replace(".", ",")
                + " ₽ / час"
        );

        Label started = new Label(
                "Начало: "
                + session.getFormattedStart()
        );

        Label source = new Label(
                session.getSourceLabel()
        );

        guests.getStyleClass().add(
                "session-card-caption"
        );

        rate.getStyleClass().add(
                "session-card-caption"
        );

        started.getStyleClass().add(
                "session-card-caption"
        );

        source.getStyleClass().add(
                "session-card-caption"
        );

        return new VBox(
                6,
                customer,
                guests,
                rate,
                started,
                source
        );
    }

    private VBox createTimer() {

        Label caption = new Label(
                "Продолжительность"
        );

        caption.getStyleClass().add(
                "session-card-caption"
        );

        timerLabel.getStyleClass().add(
                "session-card-timer"
        );

        return new VBox(
                4,
                caption,
                timerLabel
        );
    }

    private VBox createCost() {

        Label caption = new Label(
                "Текущая стоимость"
        );

        caption.getStyleClass().add(
                "session-card-caption"
        );

        costLabel.getStyleClass().add(
                "session-card-cost"
        );

        Label description = new Label(
                "Предварительная сумма к оплате"
        );

        description.getStyleClass().add(
                "session-card-caption"
        );

        return new VBox(
                4,
                caption,
                costLabel,
                description
        );
    }

    private HBox createActions(
            Runnable onDetails,
            Runnable onFinish
    ) {

        Button detailsButton =
                new Button("Подробнее");

        detailsButton.getStyleClass().add(
                "button-secondary"
        );

        detailsButton.setOnAction(
                event -> onDetails.run()
        );

        Button finishButton =
                new Button("Завершить");

        finishButton.getStyleClass().add(
                "button-primary"
        );

        finishButton.setOnAction(
                event -> onFinish.run()
        );

        detailsButton.setMaxWidth(
                Double.MAX_VALUE
        );

        finishButton.setMaxWidth(
                Double.MAX_VALUE
        );

        HBox.setHgrow(
                detailsButton,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                finishButton,
                Priority.ALWAYS
        );

        return new HBox(
                10,
                detailsButton,
                finishButton
        );
    }

    private void updateValues() {

        timerLabel.setText(
                session.getDurationLabel()
        );

        costLabel.setText(
                session.getFormattedCost()
        );
    }

    public void stopTimer() {

        timeline.stop();
    }

    public GameSession getSession() {

        return session;
    }
}
