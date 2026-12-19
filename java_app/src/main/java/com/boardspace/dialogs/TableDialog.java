
package com.boardspace.dialogs;

import com.boardspace.models.GameTable;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.text.NumberFormat;
import java.util.Locale;

public final class TableDialog extends Dialog<Void> {

    public TableDialog(GameTable table) {

        setTitle("Информация о столе");

        setHeaderText(
                "Игровой стол №" + table.tableNumber()
        );

        ButtonType close = new ButtonType(
                "Закрыть",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        getDialogPane().getButtonTypes().add(close);

        NumberFormat money =
                NumberFormat.getCurrencyInstance(
                        Locale.forLanguageTag("ru-RU")
                );

        GridPane grid = new GridPane();

        grid.setPadding(new Insets(16));
        grid.setHgap(20);
        grid.setVgap(14);

        grid.addRow(
                0,
                new Label("Номер стола:"),
                new Label(
                        String.valueOf(table.tableNumber())
                )
        );

        grid.addRow(
                1,
                new Label("Вместимость:"),
                new Label(table.capacity() + " мест")
        );

        grid.addRow(
                2,
                new Label("Тариф:"),
                new Label(
                        money.format(table.hourlyRate())
                                + " / час"
                )
        );

        grid.addRow(
                3,
                new Label("Статус:"),
                new Label(table.getStatusLabel())
        );

        grid.addRow(
                4,
                new Label("Активность:"),
                new Label(
                        table.active()
                                ? "Активен"
                                : "Неактивен"
                )
        );

        Label description = new Label(
                table.description() == null
                        ? "—"
                        : table.description()
        );

        description.setWrapText(true);
        description.setMaxWidth(260);

        grid.addRow(
                5,
                new Label("Описание:"),
                description
        );

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(450);
    }
}
