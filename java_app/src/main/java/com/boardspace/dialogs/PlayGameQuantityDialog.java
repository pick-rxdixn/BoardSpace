
package com.boardspace.dialogs;

import com.boardspace.models.PlayGame;
import com.boardspace.utils.AlertUtils;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Arrays;

public final class PlayGameQuantityDialog
        extends Dialog<PlayGameQuantityDialog.QuantityRequest> {

    private final PlayGame game;

    private final ComboBox<Operation> operationBox =
            new ComboBox<>();

    private final Spinner<Integer> amountSpinner =
            new Spinner<>(1, Integer.MAX_VALUE, 1);

    private final Label descriptionLabel =
            new Label();

    private final Label totalPreview =
            new Label();

    private final Label availablePreview =
            new Label();

    private final Label unavailablePreview =
            new Label();

    private final ButtonType saveButtonType =
            new ButtonType(
                    "Применить",
                    ButtonBar.ButtonData.OK_DONE
            );

    private QuantityRequest resultData;

    public PlayGameQuantityDialog(PlayGame game) {

        this.game = game;

        setTitle("Управление экземплярами");

        setHeaderText(game.title());

        setResizable(true);

        getDialogPane().setPrefWidth(580);

        getDialogPane().getButtonTypes().addAll(
                saveButtonType,
                ButtonType.CANCEL
        );

        configureFields();

        getDialogPane().setContent(
                createContent()
        );

        operationBox.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateOperation()
                );

        amountSpinner.valueProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updatePreview()
                );

        Node saveButton = getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.getStyleClass().add(
                "button-primary"
        );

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

        updateOperation();
    }

    private void configureFields() {

        operationBox.getItems().setAll(
                Arrays.stream(Operation.values())
                        .filter(operation ->
                                getMaximum(operation) > 0
                        )
                        .toList()
        );

        operationBox.getSelectionModel()
                .selectFirst();

        operationBox.setMaxWidth(
                Double.MAX_VALUE
        );

        amountSpinner.setEditable(false);

        amountSpinner.setMaxWidth(
                Double.MAX_VALUE
        );

        descriptionLabel.setWrapText(true);

        descriptionLabel.setStyle(
                "-fx-text-fill: #64748B;"
        );
    }

    private VBox createContent() {

        Label currentTitle = new Label(
                "Текущее состояние"
        );

        currentTitle.setStyle(
                "-fx-font-weight: bold;"
        );

        HBox current = createMetricsRow(

                createMetric(
                        "Всего",
                        new Label(
                                String.valueOf(game.quantity())
                        ),
                        "#334155"
                ),

                createMetric(
                        "Доступно",
                        new Label(
                                String.valueOf(
                                        game.availableQuantity()
                                )
                        ),
                        "#059669"
                ),

                createMetric(
                        "Недоступно",
                        new Label(
                                String.valueOf(
                                        game.unavailableQuantity()
                                )
                        ),
                        "#D97706"
                )
        );

        Label previewTitle = new Label(
                "Предварительный результат"
        );

        previewTitle.setStyle(
                "-fx-font-weight: bold;"
        );

        HBox preview = createMetricsRow(

                createMetric(
                        "Всего",
                        totalPreview,
                        "#334155"
                ),

                createMetric(
                        "Доступно",
                        availablePreview,
                        "#059669"
                ),

                createMetric(
                        "Недоступно",
                        unavailablePreview,
                        "#D97706"
                )
        );

        Label note = new Label(
                "Изменения затрагивают только игротеку. "
                + "Товарные остатки магазина не изменяются."
        );

        note.setWrapText(true);

        note.setStyle(
                "-fx-text-fill: #64748B;"
        );

        VBox content = new VBox(
                14,
                currentTitle,
                current,
                new Separator(),
                new Label("Операция *"),
                operationBox,
                descriptionLabel,
                new Label("Количество экземпляров *"),
                amountSpinner,
                new Separator(),
                previewTitle,
                preview,
                note
        );

        content.setPadding(new Insets(16));

        return content;
    }

    private HBox createMetricsRow(
            VBox... metrics
    ) {

        HBox row = new HBox(10);

        for (VBox metric : metrics) {

            HBox.setHgrow(
                    metric,
                    Priority.ALWAYS
            );

            row.getChildren().add(metric);
        }

        return row;
    }

    private VBox createMetric(
            String title,
            Label value,
            String color
    ) {

        Label caption = new Label(title);

        caption.setStyle(
                "-fx-text-fill: #64748B;"
                + "-fx-font-size: 12px;"
        );

        value.setStyle(
                "-fx-font-size: 26px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";"
        );

        VBox metric = new VBox(
                6,
                caption,
                value
        );

        metric.setAlignment(Pos.CENTER_LEFT);

        metric.setPadding(new Insets(12));

        metric.setMaxWidth(Double.MAX_VALUE);

        metric.setPrefWidth(150);

        metric.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 8px;"
                + "-fx-border-color: #E2E8F0;"
                + "-fx-border-radius: 8px;"
        );

        return metric;
    }

    private int getMaximum(Operation operation) {

        if (operation == null || !game.active()) {
            return 0;
        }

        return switch (operation) {

            case INCREASE ->
                    Integer.MAX_VALUE - game.quantity();

            case DECREASE_AVAILABLE, MAKE_UNAVAILABLE ->
                    game.availableQuantity();

            case DECREASE_UNAVAILABLE, RESTORE ->
                    game.unavailableQuantity();
        };
    }

    private void updateOperation() {

        Operation operation =
                operationBox.getValue();

        int maximum = getMaximum(operation);

        Node saveButton = getDialogPane()
                .lookupButton(saveButtonType);

        saveButton.setDisable(maximum <= 0);

        amountSpinner.setDisable(maximum <= 0);

        if (maximum <= 0) {

            descriptionLabel.setText(
                    "Нет доступных операций."
            );

            updatePreview();

            return;
        }

        amountSpinner.setValueFactory(
                new SpinnerValueFactory
                        .IntegerSpinnerValueFactory(
                                1,
                                maximum,
                                1
                        )
        );

        descriptionLabel.setText(
                operation.getDescription()
        );

        updatePreview();
    }

    private void updatePreview() {

        Operation operation =
                operationBox.getValue();

        int amount = amountSpinner.getValue();

        int total = game.quantity();

        int unavailable =
                game.unavailableQuantity();

        if (operation != null
                && getMaximum(operation) > 0) {

            amount = Math.min(
                    amount,
                    getMaximum(operation)
            );

            switch (operation) {

                case INCREASE ->
                        total += amount;

                case DECREASE_AVAILABLE ->
                        total -= amount;

                case DECREASE_UNAVAILABLE -> {

                    total -= amount;
                    unavailable -= amount;
                }

                case MAKE_UNAVAILABLE ->
                        unavailable += amount;

                case RESTORE ->
                        unavailable -= amount;
            }
        }

        totalPreview.setText(
                String.valueOf(total)
        );

        availablePreview.setText(
                String.valueOf(total - unavailable)
        );

        unavailablePreview.setText(
                String.valueOf(unavailable)
        );
    }

    private QuantityRequest buildRequest() {

        Operation operation =
                operationBox.getValue();

        if (operation == null) {

            throw new IllegalArgumentException(
                    "Выберите операцию."
            );
        }

        int amount = amountSpinner.getValue();

        if (amount <= 0
                || amount > getMaximum(operation)) {

            throw new IllegalArgumentException(
                    "Недопустимое количество экземпляров."
            );
        }

        return new QuantityRequest(
                operation,
                amount
        );
    }

    public enum Operation {

        INCREASE(
                "Добавить экземпляры",
                "Увеличение общего количества игротеки."
        ),

        DECREASE_AVAILABLE(
                "Списать доступные экземпляры",
                "Удаление исправных экземпляров из игротеки."
        ),

        DECREASE_UNAVAILABLE(
                "Списать недоступные экземпляры",
                "Удаление повреждённых или неполных экземпляров."
        ),

        MAKE_UNAVAILABLE(
                "Отметить недоступными",
                "Экземпляры остаются в игротеке, "
                + "но становятся недоступными для посетителей."
        ),

        RESTORE(
                "Восстановить экземпляры",
                "Возвращение недоступных экземпляров "
                + "в рабочее состояние."
        );

        private final String title;

        private final String description;

        Operation(
                String title,
                String description
        ) {

            this.title = title;
            this.description = description;
        }

        public String getDescription() {

            return description;
        }

        @Override
        public String toString() {

            return title;
        }
    }

    public record QuantityRequest(
            Operation operation,
            int amount
    ) {
    }
}
