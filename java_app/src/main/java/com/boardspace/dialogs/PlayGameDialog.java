
package com.boardspace.dialogs;

import com.boardspace.models.AvailablePlayGame;
import com.boardspace.utils.AlertUtils;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public final class PlayGameDialog
        extends Dialog<PlayGameDialog.CreateRequest> {

    private final ComboBox<AvailablePlayGame> gameBox =
            new ComboBox<>();

    private final Spinner<Integer> quantitySpinner =
            new Spinner<>(0, Integer.MAX_VALUE, 1);

    private final Spinner<Integer> unavailableSpinner =
            new Spinner<>(0, 1, 0);

    private final TextArea notesArea =
            new TextArea();

    private final Label availableLabel =
            new Label();

    private final ButtonType saveButtonType =
            new ButtonType(
                    "Добавить игру",
                    ButtonBar.ButtonData.OK_DONE
            );

    private CreateRequest resultData;

    public PlayGameDialog(
            List<AvailablePlayGame> games
    ) {

        setTitle("Добавление игры в игротеку");

        setHeaderText(
                "Создание записи игровой зоны"
        );

        setResizable(true);

        getDialogPane().setPrefWidth(520);

        getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        configureFields(games);

        getDialogPane().setContent(
                createContent()
        );

        quantitySpinner.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateUnavailableLimit()
                );

        unavailableSpinner.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updatePreview()
                );

        Node saveButton = getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.getStyleClass().add(
                "button-primary"
        );

        saveButton.setDisable(games.isEmpty());

        saveButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    try {

                        resultData = buildRequest();

                    } catch (Exception error) {

                        event.consume();

                        AlertUtils.warning(
                                "Проверьте данные",
                                error.getMessage()
                        );
                    }
                }
        );

        setResultConverter(
                button -> button == saveButtonType
                        ? resultData
                        : null
        );

        updatePreview();
    }

    private void configureFields(
            List<AvailablePlayGame> games
    ) {

        gameBox.getItems().setAll(games);

        gameBox.setPromptText(
                "Выберите настольную игру"
        );

        gameBox.setMaxWidth(Double.MAX_VALUE);

        quantitySpinner.setEditable(false);

        quantitySpinner.setMaxWidth(
                Double.MAX_VALUE
        );

        unavailableSpinner.setEditable(false);

        unavailableSpinner.setMaxWidth(
                Double.MAX_VALUE
        );

        notesArea.setPromptText(
                "Состояние, комплектация, особенности..."
        );

        notesArea.setWrapText(true);
        notesArea.setPrefRowCount(3);
    }

    private VBox createContent() {

        Label description = new Label(
                "Экземпляры игротеки учитываются "
                + "отдельно от товарных остатков магазина."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #64748B;"
        );

        Label availableTitle = new Label(
                "Доступно для посетителей"
        );

        availableTitle.setStyle(
                "-fx-text-fill: #065F46;"
        );

        availableLabel.setStyle(
                "-fx-font-size: 30px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        VBox preview = new VBox(
                6,
                availableTitle,
                availableLabel
        );

        preview.setPadding(new Insets(16));

        preview.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-border-color: #A7F3D0;"
                + "-fx-border-radius: 10px;"
        );

        VBox content = new VBox(
                14,
                description,
                createField("Настольная игра *", gameBox),
                createField("Общее количество *", quantitySpinner),
                createField("Недоступные экземпляры", unavailableSpinner),
                createField("Примечание", notesArea),
                preview
        );

        content.setPadding(new Insets(16));

        if (gameBox.getItems().isEmpty()) {

            Label empty = new Label(
                    "Нет игр, доступных для добавления."
            );

            empty.setWrapText(true);

            empty.setStyle(
                    "-fx-text-fill: #B45309;"
            );

            content.getChildren().add(1, empty);
        }

        return content;
    }

    private VBox createField(
            String title,
            Node field
    ) {

        Label label = new Label(title);

        label.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        return new VBox(6, label, field);
    }

    private void updateUnavailableLimit() {

        int total = quantitySpinner.getValue();

        int unavailable = Math.min(
                unavailableSpinner.getValue(),
                total
        );

        unavailableSpinner.setValueFactory(
                new SpinnerValueFactory
                        .IntegerSpinnerValueFactory(
                                0,
                                total,
                                unavailable
                        )
        );

        updatePreview();
    }

    private void updatePreview() {

        int available =
                quantitySpinner.getValue()
                - unavailableSpinner.getValue();

        availableLabel.setText(
                String.valueOf(available)
        );
    }

    private CreateRequest buildRequest() {

        AvailablePlayGame game =
                gameBox.getValue();

        if (game == null) {

            throw new IllegalArgumentException(
                    "Выберите настольную игру."
            );
        }

        int quantity = quantitySpinner.getValue();

        int unavailable =
                unavailableSpinner.getValue();

        if (quantity < 0
                || unavailable < 0
                || unavailable > quantity) {

            throw new IllegalArgumentException(
                    "Некорректное количество экземпляров."
            );
        }

        return new CreateRequest(
                game.id(),
                quantity,
                unavailable,
                notesArea.getText()
        );
    }

    public record CreateRequest(
            int gameId,
            int quantity,
            int unavailableQuantity,
            String notes
    ) {
    }
}
