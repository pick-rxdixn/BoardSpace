
package com.boardspace.components;

import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.utils.AlertUtils;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Consumer;

public final class ReportPeriodFilter extends VBox {

    private final ComboBox<String> presetBox =
            new ComboBox<>();

    private final DatePicker startDate =
            new DatePicker();

    private final DatePicker endDate =
            new DatePicker();

    private final Button applyButton =
            new Button("Сформировать отчёт");

    private final Label periodLabel =
            new Label();

    private final Consumer<ReportPeriod> onApply;

    private ReportPeriod appliedPeriod =
            ReportPeriod.lastThirtyDays();

    private boolean updating;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public ReportPeriodFilter(
            Consumer<ReportPeriod> onApply
    ) {

        this.onApply = Objects.requireNonNull(onApply);

        setSpacing(12);

        getStyleClass().add("filter-panel");

        configureControls();

        getChildren().addAll(
                createTitle(),
                createFields(),
                createActions(),
                periodLabel
        );

        presetBox.setValue("Последние 30 дней");

        setDates(appliedPeriod);

        updatePeriodLabel();
    }

    private Label createTitle() {

        Label title = new Label(
                "Период отчётности"
        );

        title.getStyleClass().add(
                "report-section-title"
        );

        return title;
    }

    private void configureControls() {

        presetBox.getItems().setAll(
                "Сегодня",
                "Последние 7 дней",
                "Последние 30 дней",
                "Текущий месяц",
                "Период по умолчанию",
                "Произвольный период"
        );

        presetBox.setPrefWidth(220);

        startDate.setPrefWidth(150);
        endDate.setPrefWidth(150);

        startDate.setPromptText("Дата начала");
        endDate.setPromptText("Дата окончания");

        startDate.setEditable(false);
        endDate.setEditable(false);

        presetBox.setOnAction(
                event -> applyPreset()
        );

        startDate.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        markCustomPeriod()
        );

        endDate.valueProperty().addListener(
                (obs, oldValue, newValue) ->
                        markCustomPeriod()
        );

        applyButton.getStyleClass().add(
                "button-primary"
        );

        applyButton.setOnAction(
                event -> applyPeriod()
        );

        periodLabel.getStyleClass().add(
                "report-period-label"
        );

        periodLabel.setWrapText(true);
    }

    private FlowPane createFields() {

        FlowPane fields = new FlowPane();

        fields.setHgap(12);
        fields.setVgap(10);

        fields.getChildren().addAll(
                createField(
                        "Период",
                        presetBox
                ),
                createField(
                        "Дата начала",
                        startDate
                ),
                createField(
                        "Дата окончания",
                        endDate
                )
        );

        return fields;
    }

    private VBox createField(
            String title,
            Control control
    ) {

        Label label = new Label(title);

        label.getStyleClass().add(
                "report-field-label"
        );

        return new VBox(
                5,
                label,
                control
        );
    }

    private FlowPane createActions() {

        Button resetButton =
                new Button("Сбросить");

        resetButton.getStyleClass().add(
                "button-secondary"
        );

        resetButton.setOnAction(
                event -> reset()
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.getChildren().addAll(
                applyButton,
                resetButton
        );

        return actions;
    }

    private void applyPreset() {

        if (updating) {
            return;
        }

        String selected =
                presetBox.getValue();

        if (selected == null) {
            return;
        }

        ReportPeriod period = switch (selected) {

            case "Сегодня" ->
                    ReportPeriod.today();

            case "Последние 7 дней" ->
                    ReportPeriod.lastSevenDays();

            case "Последние 30 дней" ->
                    ReportPeriod.lastThirtyDays();

            case "Текущий месяц" ->
                    ReportPeriod.currentMonth();

            case "Период по умолчанию" ->
                    new ReportPeriod(null, null);

            default -> null;
        };

        if (period != null) {

            setDates(period);
        }
    }

    private void setDates(
            ReportPeriod period
    ) {

        updating = true;

        try {

            startDate.setValue(
                    period.startDate()
            );

            endDate.setValue(
                    period.endDate()
            );

        } finally {

            updating = false;
        }
    }

    private void markCustomPeriod() {

        if (updating) {
            return;
        }

        updating = true;

        try {

            presetBox.setValue(
                    "Произвольный период"
            );

        } finally {

            updating = false;
        }
    }

    private void applyPeriod() {

        try {

            ReportPeriod period =
                    new ReportPeriod(
                            startDate.getValue(),
                            endDate.getValue()
                    );

            appliedPeriod = period;

            updatePeriodLabel();

            onApply.accept(period);

        } catch (IllegalArgumentException error) {

            AlertUtils.warning(
                    "Некорректный период",
                    error.getMessage()
            );
        }
    }

    private void reset() {

        presetBox.setValue(
                "Последние 30 дней"
        );

        setDates(
                ReportPeriod.lastThirtyDays()
        );

        applyPeriod();
    }

    private void updatePeriodLabel() {

        LocalDate start =
                appliedPeriod.startDate();

        LocalDate end =
                appliedPeriod.endDate();

        if (start == null && end == null) {

            periodLabel.setText(
                    "Применённый фильтр: "
                    + "период по умолчанию сервера"
            );

            return;
        }

        String startText = start == null
                ? "Без ограничения"
                : start.format(DATE_FORMAT);

        String endText = end == null
                ? "Без ограничения"
                : end.format(DATE_FORMAT);

        periodLabel.setText(
                "Применённый фильтр: "
                + startText
                + " — "
                + endText
        );
    }

    public ReportPeriod getAppliedPeriod() {

        return appliedPeriod;
    }

    public void setBusy(boolean busy) {

        setDisable(busy);
    }
}
