
package com.boardspace.dialogs;

import com.boardspace.models.CartPreview;
import com.boardspace.models.CartPreviewItem;
import com.boardspace.models.Customer;
import com.boardspace.models.PaymentMethod;

import com.boardspace.utils.AlertUtils;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;

import java.text.NumberFormat;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class CheckoutDialog
        extends Dialog<CheckoutDialog.CheckoutRequest> {

    private final CartPreview preview;

    private final ComboBox<Customer> customerBox =
            new ComboBox<>();

    private final ComboBox<PaymentMethod> paymentBox =
            new ComboBox<>();

    private final TextArea notesArea =
            new TextArea();

    private final ButtonType checkoutButton =
            new ButtonType(
                    "Подтвердить продажу",
                    ButtonBar.ButtonData.OK_DONE
            );

    private static final NumberFormat MONEY_FORMAT =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public CheckoutDialog(
            CartPreview preview,
            List<Customer> customers
    ) {

        this.preview = preview;

        setTitle("Оформление продажи");

        setHeaderText(
                "Проверьте данные покупки"
        );

        setResizable(true);

        getDialogPane().setPrefWidth(620);

        getDialogPane().setPrefHeight(600);

        getDialogPane().getButtonTypes().addAll(
                checkoutButton,
                ButtonType.CANCEL
        );

        configureFields(customers);

        getDialogPane().setContent(
                createContent()
        );

        configureButtons();
    }

    private void configureFields(
            List<Customer> customers
    ) {

        customerBox.getItems().setAll(

                customers.stream()
                        .filter(Customer::active)
                        .toList()
        );

        customerBox.setPromptText(
                "Без регистрации"
        );

        customerBox.setMaxWidth(
                Double.MAX_VALUE
        );

        paymentBox.getItems().setAll(
                PaymentMethod.values()
        );

        paymentBox.setValue(
                PaymentMethod.CARD
        );

        paymentBox.setMaxWidth(
                Double.MAX_VALUE
        );

        notesArea.setPromptText(
                "Дополнительная информация о покупке"
        );

        notesArea.setPrefRowCount(3);

        notesArea.setWrapText(true);
    }

    private ScrollPane createContent() {

        VBox content = new VBox(16);

        content.setPadding(
                new Insets(12)
        );

        content.getChildren().addAll(
                createSuccessPanel(),
                createItemsTable(),
                createTotalPanel(),
                createCustomerSection(),
                createPaymentSection(),
                createNotesSection()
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

    private VBox createSuccessPanel() {

        Label title = new Label(
                "Корзина проверена сервером"
        );

        title.setStyle(
                "-fx-text-fill: #047857;"
                + "-fx-font-weight: bold;"
                + "-fx-font-size: 14px;"
        );

        Label description = new Label(
                "Цены и остатки проверены. "
                + "При оформлении сервер повторно "
                + "проверит доступность товаров."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-text-fill: #065F46;"
        );

        VBox panel = new VBox(
                6,
                title,
                description
        );

        panel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 8px;"
                + "-fx-padding: 14px;"
        );

        return panel;
    }

    private TableView<CartPreviewItem>
            createItemsTable() {

        TableView<CartPreviewItem> table =
                new TableView<>();

        table.setPrefHeight(180);

        table.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.getColumns().add(
                createColumn(
                        "Товар",
                        CartPreviewItem::title,
                        170
                )
        );

        table.getColumns().add(
                createColumn(
                        "Кол-во",
                        item -> String.valueOf(
                                item.quantity()
                        ),
                        60
                )
        );

        table.getColumns().add(
                createColumn(
                        "Цена",
                        item -> formatMoney(
                                item.unitPrice()
                        ),
                        110
                )
        );

        table.getColumns().add(
                createColumn(
                        "Сумма",
                        item -> formatMoney(
                                item.subtotal()
                        ),
                        110
                )
        );

        table.getItems().setAll(
                preview.items()
        );

        return table;
    }

    private TableColumn<CartPreviewItem, String>
            createColumn(
                    String title,
                    Function<CartPreviewItem, String> extractor,
                    double width
            ) {

        TableColumn<CartPreviewItem, String> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        extractor.apply(
                                cell.getValue()
                        )
                )
        );

        return column;
    }

    private VBox createTotalPanel() {

        Label quantityLabel = new Label(
                "Количество товаров: "
                + preview.totalQuantity()
        );

        quantityLabel.setStyle(
                "-fx-text-fill: #64748B;"
        );

        Label totalTitle = new Label(
                "Итого к оплате"
        );

        totalTitle.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-text-fill: #334155;"
        );

        Label totalValue = new Label(
                formatMoney(
                        preview.totalAmount()
                )
        );

        totalValue.setStyle(
                "-fx-font-size: 28px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        VBox panel = new VBox(
                6,
                quantityLabel,
                totalTitle,
                totalValue
        );

        panel.setAlignment(
                Pos.CENTER_RIGHT
        );

        panel.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 10px;"
                + "-fx-padding: 16px;"
        );

        return panel;
    }

    private VBox createCustomerSection() {

        Label title = createFieldLabel(
                "Покупатель"
        );

        Button clearButton =
                new Button("Сбросить");

        clearButton.setOnAction(
                event -> customerBox.setValue(null)
        );

        HBox row = new HBox(
                8,
                customerBox,
                clearButton
        );

        row.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(
                customerBox,
                Priority.ALWAYS
        );

        Label hint = new Label(
                "Регистрация покупателя необязательна."
        );

        hint.setStyle(
                "-fx-text-fill: #64748B;"
                + "-fx-font-size: 12px;"
        );

        return new VBox(
                6,
                title,
                row,
                hint
        );
    }

    private VBox createPaymentSection() {

        return new VBox(
                6,
                createFieldLabel("Способ оплаты"),
                paymentBox
        );
    }

    private VBox createNotesSection() {

        return new VBox(
                6,
                createFieldLabel(
                        "Примечание (необязательно)"
                ),
                notesArea
        );
    }

    private Label createFieldLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        return label;
    }

    private void configureButtons() {

        Button button = (Button)
                getDialogPane().lookupButton(
                        checkoutButton
                );

        button.setStyle(
                "-fx-background-color: #059669;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8px;"
        );

        button.addEventFilter(

                javafx.event.ActionEvent.ACTION,

                event -> {

                    try {

                        buildRequest();

                    } catch (IllegalArgumentException error) {

                        event.consume();

                        AlertUtils.warning(
                                "Проверьте данные",
                                error.getMessage()
                        );
                    }
                }
        );

        setResultConverter(
                buttonType -> {

                    if (buttonType == checkoutButton) {

                        return buildRequest();
                    }

                    return null;
                }
        );
    }

    private CheckoutRequest buildRequest() {

        if (preview.items() == null
                || preview.items().isEmpty()) {

            throw new IllegalArgumentException(
                    "Корзина пуста."
            );
        }

        PaymentMethod paymentMethod =
                paymentBox.getValue();

        if (paymentMethod == null) {

            throw new IllegalArgumentException(
                    "Выберите способ оплаты."
            );
        }

        Customer customer =
                customerBox.getValue();

        if (customer != null && !customer.active()) {

            throw new IllegalArgumentException(
                    "Выбранный клиент находится в архиве."
            );
        }

        Integer customerId =
                customer == null
                        ? null
                        : customer.id();

        String notes =
                notesArea.getText().trim();

        return new CheckoutRequest(

                customerId,

                paymentMethod,

                notes.isBlank()
                        ? null
                        : notes
        );
    }

    private static String formatMoney(
            BigDecimal amount
    ) {

        return MONEY_FORMAT.format(amount);
    }

    public record CheckoutRequest(

            Integer customerId,

            PaymentMethod paymentMethod,

            String notes

    ) {
    }
}
