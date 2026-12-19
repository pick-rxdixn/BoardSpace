
package com.boardspace.dialogs;

import com.boardspace.models.Game;
import com.boardspace.models.Category;
import com.boardspace.utils.AlertUtils;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GameDialog
        extends Dialog<Map<String, Object>> {

    private final TextField title = new TextField();
    private final TextField publisher = new TextField();
    private final TextArea description = new TextArea();

    private final ComboBox<Category> category =
            new ComboBox<>();

    private final TextField minPlayers =
            new TextField("2");

    private final TextField maxPlayers =
            new TextField("4");

    private final TextField minAge =
            new TextField("8");

    private final TextField duration =
            new TextField("45");

    private final TextField price =
            new TextField("0");

    private final TextField stock =
            new TextField("0");

    private Map<String, Object> result;

    public GameDialog(
            List<Category> categories,
            Game game
    ) {

        boolean editing = game != null;

        setTitle(editing
                ? "Редактирование игры"
                : "Добавление игры");

        setHeaderText(editing
                ? "Изменение информации о товаре"
                : "Новая настольная игра");

        ButtonType save = new ButtonType(
                "Сохранить",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancel = new ButtonType(
                "Отмена",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        getDialogPane().getButtonTypes()
                .addAll(save, cancel);

        category.setItems(
                FXCollections.observableArrayList(
                        categories
                )
        );

        category.setMaxWidth(Double.MAX_VALUE);

        description.setPrefRowCount(3);
        description.setWrapText(true);

        GridPane grid = new GridPane();

        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));

        grid.addRow(0, new Label("Название *"), title);
        grid.addRow(1, new Label("Категория *"), category);
        grid.addRow(2, new Label("Издательство"), publisher);
        grid.addRow(3, new Label("Описание"), description);
        grid.addRow(4, new Label("Минимум игроков"), minPlayers);
        grid.addRow(5, new Label("Максимум игроков"), maxPlayers);
        grid.addRow(6, new Label("Возраст"), minAge);
        grid.addRow(7, new Label("Длительность, мин."), duration);
        grid.addRow(8, new Label("Цена, ₽"), price);

        if (!editing) {
            grid.addRow(9, new Label("Начальный остаток"), stock);
        }

        if (editing) {

            title.setText(game.title());
            publisher.setText(game.publisher());
            description.setText(game.description());

            minPlayers.setText(
                    String.valueOf(game.minPlayers())
            );

            maxPlayers.setText(
                    String.valueOf(game.maxPlayers())
            );

            minAge.setText(
                    String.valueOf(game.minAge())
            );

            duration.setText(
                    String.valueOf(game.durationMinutes())
            );

            price.setText(
                    game.price().toPlainString()
            );

            stock.setText(
                    String.valueOf(game.stock())
            );

            categories.stream()
                    .filter(c -> c.id() == game.categoryId())
                    .findFirst()
                    .ifPresent(category::setValue);
        }

        getDialogPane().setContent(grid);
        getDialogPane().setPrefWidth(520);

        getDialogPane().lookupButton(save)
                .addEventFilter(
                        javafx.event.ActionEvent.ACTION,
                        event -> {

                            try {
                                result = collectData(editing);

                            } catch (IllegalArgumentException ex) {

                                event.consume();

                                AlertUtils.warning(
                                        "Проверьте данные",
                                        ex.getMessage()
                                );
                            }
                        }
                );

        setResultConverter(button ->
                button == save ? result : null
        );
    }

    private Map<String, Object> collectData(
            boolean editing
    ) {

        String name = title.getText().trim();

        if (name.isEmpty() || name.length() > 200) {

            throw new IllegalArgumentException(
                    "Название должно содержать от 1 до 200 символов"
            );
        }

        if (category.getValue() == null) {

            throw new IllegalArgumentException(
                    "Выберите категорию"
            );
        }

        if (publisher.getText().trim().length() > 150) {

            throw new IllegalArgumentException(
                    "Название издательства слишком длинное"
            );
        }

        int min = parseInt(minPlayers, "Минимум игроков");
        int max = parseInt(maxPlayers, "Максимум игроков");
        int age = parseInt(minAge, "Возраст");
        int minutes = parseInt(duration, "Продолжительность");
        int quantity = parseInt(stock, "Остаток");

        if (min < 1 || max < min) {

            throw new IllegalArgumentException(
                    "Некорректное количество игроков"
            );
        }

        if (age < 0 || minutes < 1 || quantity < 0) {

            throw new IllegalArgumentException(
                    "Проверьте возраст, длительность и остаток"
            );
        }

        BigDecimal cost;

        try {

            cost = new BigDecimal(
                    price.getText().trim().replace(",", ".")
            );

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    "Введите корректную цену"
            );
        }

        if (cost.signum() < 0
                || cost.scale() > 2
                || cost.compareTo(
                        new BigDecimal("99999999.99")
                ) > 0) {

            throw new IllegalArgumentException(
                    "Некорректная цена товара"
            );
        }

        Map<String, Object> data = new HashMap<>();

        data.put("title", name);
        data.put("category_id", category.getValue().id());
        data.put("publisher", optionalText(publisher.getText()));
        data.put("description", optionalText(description.getText()));
        data.put("min_players", min);
        data.put("max_players", max);
        data.put("min_age", age);
        data.put("duration_minutes", minutes);
        data.put("price", cost);
        data.put("stock", quantity);

        return data;
    }

    private int parseInt(
            TextField field,
            String name
    ) {

        try {

            return Integer.parseInt(
                    field.getText().trim()
            );

        } catch (NumberFormatException ex) {

            throw new IllegalArgumentException(
                    name + ": введите целое число"
            );
        }
    }

    private String optionalText(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}
