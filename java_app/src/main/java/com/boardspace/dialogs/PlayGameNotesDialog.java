
package com.boardspace.dialogs;

import com.boardspace.models.PlayGame;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public final class PlayGameNotesDialog
        extends Dialog<String> {

    private final TextArea notesArea =
            new TextArea();

    private final ButtonType saveButtonType =
            new ButtonType(
                    "Сохранить",
                    ButtonBar.ButtonData.OK_DONE
            );

    public PlayGameNotesDialog(PlayGame game) {

        setTitle("Редактирование примечания");

        setHeaderText(game.title());

        setResizable(true);

        getDialogPane().setPrefWidth(500);

        getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        notesArea.setText(
                game.notes() == null
                        ? ""
                        : game.notes()
        );

        notesArea.setPromptText(
                "Введите информацию о состоянии игры..."
        );

        notesArea.setWrapText(true);

        notesArea.setPrefRowCount(6);

        Label description = new Label(
                "Укажите состояние экземпляров, "
                + "комплектацию, повреждения "
                + "или необходимые действия."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #64748B;"
        );

        Label quantityLabel = new Label(

                "Всего: " + game.quantity()

                + "  |  Доступно: "
                + game.availableQuantity()

                + "  |  Недоступно: "
                + game.unavailableQuantity()
        );

        quantityLabel.setStyle(
                "-fx-text-fill: #334155;"
                + "-fx-font-weight: bold;"
        );

        Button clearButton =
                new Button("Очистить примечание");

        clearButton.getStyleClass().add(
                "button-secondary"
        );

        clearButton.setOnAction(
                event -> notesArea.clear()
        );

        VBox content = new VBox(
                12,
                quantityLabel,
                description,
                new Label("Примечание"),
                notesArea,
                clearButton
        );

        content.setPadding(new Insets(16));

        getDialogPane().setContent(content);

        getDialogPane()
                .lookupButton(saveButtonType)
                .getStyleClass()
                .add("button-primary");

        setResultConverter(
                button -> button == saveButtonType
                        ? notesArea.getText().trim()
                        : null
        );
    }
}
