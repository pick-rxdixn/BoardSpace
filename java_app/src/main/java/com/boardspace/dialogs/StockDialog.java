
package com.boardspace.dialogs;

import com.boardspace.models.Game;
import com.boardspace.utils.AlertUtils;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public final class StockDialog extends Dialog<Integer> {

    private int quantityChange;

    public StockDialog(Game game) {

        setTitle("Изменение остатка");
        setHeaderText(game.title());

        ButtonType save = new ButtonType(
                "Подтвердить",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancel = new ButtonType(
                "Отмена",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        getDialogPane().getButtonTypes()
                .addAll(save, cancel);

        Label currentStock = new Label(
                "Текущий остаток: " + game.stock() + " шт."
        );

        ComboBox<String> operation = new ComboBox<>();

        operation.getItems().addAll(
                "Поступление",
                "Списание"
        );

        operation.setValue("Поступление");
        operation.setMaxWidth(Double.MAX_VALUE);

        TextField quantity = new TextField("1");

        Label preview = new Label(
                "Новый остаток: " + ((long) game.stock() + 1)
        );

        Runnable updatePreview = () -> {

            try {

                int amount = Integer.parseInt(
                        quantity.getText().trim()
                );

                long next = "Списание".equals(operation.getValue())
                        ? (long) game.stock() - amount
                        : (long) game.stock() + amount;

                preview.setText(
                        "Новый остаток: " + next
                );

            } catch (NumberFormatException ex) {

                preview.setText(
                        "Новый остаток: —"
                );
            }
        };

        quantity.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        updatePreview.run()
        );

        operation.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        updatePreview.run()
        );

        VBox content = new VBox(
                12,
                currentStock,
                new Label("Операция"),
                operation,
                new Label("Количество"),
                quantity,
                preview
        );

        content.setPadding(new Insets(15));

        getDialogPane().setContent(content);
        getDialogPane().setPrefWidth(380);

        getDialogPane().lookupButton(save)
                .addEventFilter(
                        javafx.event.ActionEvent.ACTION,
                        event -> {

                            try {

                                int amount = Integer.parseInt(
                                        quantity.getText().trim()
                                );

                                if (amount <= 0) {
                                    throw new IllegalArgumentException(
                                            "Количество должно быть больше нуля"
                                    );
                                }

                                quantityChange =
                                        "Списание".equals(operation.getValue())
                                                ? -amount
                                                : amount;

                                long next =
                                        (long) game.stock() + quantityChange;

                                if (next < 0 || next > Integer.MAX_VALUE) {

                                    throw new IllegalArgumentException(
                                            "Недопустимый новый остаток"
                                    );
                                }

                            } catch (IllegalArgumentException ex) {

                                event.consume();

                                AlertUtils.warning(
                                        "Некорректное количество",
                                        ex.getMessage()
                                );
                            }
                        }
                );

        setResultConverter(button ->
                button == save ? quantityChange : null
        );
    }
}
