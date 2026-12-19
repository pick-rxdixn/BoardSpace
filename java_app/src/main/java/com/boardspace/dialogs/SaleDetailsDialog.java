
package com.boardspace.dialogs;

import com.boardspace.models.Sale;
import com.boardspace.models.SaleItem;
import com.boardspace.models.SaleDetails;
import com.boardspace.models.SaleReceipt;

import javafx.beans.property.ReadOnlyStringWrapper;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Function;

public final class SaleDetailsDialog
        extends Dialog<Void> {

    private final SaleDetails details;

    private final SaleReceipt receipt;

    private final Label copyStatus =
            new Label();

    private static final NumberFormat MONEY_FORMAT =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public SaleDetailsDialog(
            SaleDetails details,
            SaleReceipt receipt
    ) {

        this.details = details;
        this.receipt = receipt;

        setTitle(
                "Продажа №" + details.sale().id()
        );

        setHeaderText(
                "Подробная информация о покупке"
        );

        setResizable(true);

        getDialogPane().setPrefWidth(680);
        getDialogPane().setPrefHeight(620);

        getDialogPane().getButtonTypes().add(
                new ButtonType(
                        "Закрыть",
                        ButtonBar.ButtonData.CANCEL_CLOSE
                )
        );

        getDialogPane().setContent(
                createContent()
        );
    }

    private ScrollPane createContent() {

        VBox content = new VBox(16);

        content.setPadding(new Insets(12));

        content.getChildren().addAll(
                createHeaderPanel(),
                createInformationPanel(),
                createItemsTable(),
                createSummaryPanel(),
                createNotesPanel(),
                createReceiptActions()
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

    private VBox createHeaderPanel() {

        Label brand = new Label("BoardSpace");

        brand.setStyle(
                "-fx-font-size: 26px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        Label title = new Label(
                "Продажа №" + details.sale().id()
        );

        title.setStyle(
                "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #0F172A;"
        );

        Label status = new Label(
                "Продажа оформлена"
        );

        status.setStyle(
                "-fx-text-fill: #047857;"
                + "-fx-font-weight: bold;"
        );

        VBox panel = new VBox(
                6,
                brand,
                title,
                status
        );

        panel.setAlignment(Pos.CENTER);

        panel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-padding: 18px;"
        );

        return panel;
    }

    private GridPane createInformationPanel() {

        Sale sale = details.sale();

        GridPane grid = new GridPane();

        grid.setHgap(20);
        grid.setVgap(12);

        ColumnConstraints left =
                new ColumnConstraints();

        left.setPercentWidth(50);

        ColumnConstraints right =
                new ColumnConstraints();

        right.setPercentWidth(50);

        grid.getColumnConstraints().addAll(
                left,
                right
        );

        grid.add(
                createField(
                        "Дата и время",
                        sale.getFormattedDate()
                ),
                0,
                0
        );

        grid.add(
                createField(
                        "Способ оплаты",
                        sale.getPaymentLabel()
                ),
                1,
                0
        );

        grid.add(
                createField(
                        "Покупатель",
                        sale.getCustomerLabel()
                ),
                0,
                1,
                2,
                1
        );

        grid.setStyle(
                "-fx-background-color: #F8FAFC;"
                + "-fx-background-radius: 10px;"
                + "-fx-padding: 16px;"
        );

        return grid;
    }

    private VBox createField(
            String title,
            String value
    ) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 12px;"
                + "-fx-text-fill: #64748B;"
        );

        Label valueLabel = new Label(value);

        valueLabel.setWrapText(true);

        valueLabel.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        return new VBox(
                5,
                titleLabel,
                valueLabel
        );
    }

    private TableView<SaleItem> createItemsTable() {

        TableView<SaleItem> table =
                new TableView<>();

        table.setPrefHeight(200);

        table.setPlaceholder(
                new Label("Нет товаров")
        );

        table.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.getColumns().add(
                createColumn(
                        "Настольная игра",
                        SaleItem::title,
                        200
                )
        );

        table.getColumns().add(
                createColumn(
                        "Кол-во",
                        item -> String.valueOf(
                                item.quantity()
                        ),
                        65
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
                details.items()
        );

        return table;
    }

    private TableColumn<SaleItem, String>
            createColumn(
                    String title,
                    Function<SaleItem, String> extractor,
                    double width
            ) {

        TableColumn<SaleItem, String> column =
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

    private VBox createSummaryPanel() {

        Sale sale = details.sale();

        Label itemsCount = new Label(
                "Позиций: " + sale.itemsCount()
        );

        Label quantity = new Label(
                "Всего товаров: "
                + sale.totalQuantity()
        );

        itemsCount.setStyle(
                "-fx-text-fill: #64748B;"
        );

        quantity.setStyle(
                "-fx-text-fill: #64748B;"
        );

        HBox counters = new HBox(
                16,
                itemsCount,
                quantity
        );

        counters.setAlignment(Pos.CENTER_RIGHT);

        Label totalTitle = new Label(
                "Итого оплачено"
        );

        totalTitle.setStyle(
                "-fx-font-weight: bold;"
                + "-fx-text-fill: #334155;"
        );

        Label totalValue = new Label(
                formatMoney(sale.totalAmount())
        );

        totalValue.setStyle(
                "-fx-font-size: 30px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #059669;"
        );

        VBox panel = new VBox(
                8,
                counters,
                totalTitle,
                totalValue
        );

        panel.setAlignment(Pos.CENTER_RIGHT);

        panel.setStyle(
                "-fx-background-color: #ECFDF5;"
                + "-fx-background-radius: 10px;"
                + "-fx-padding: 16px;"
        );

        return panel;
    }

    private VBox createNotesPanel() {

        return createField(
                "Примечание",
                details.sale().getNotesLabel()
        );
    }

    private VBox createReceiptActions() {

        Button copyButton =
                new Button("Копировать чек");

        copyButton.setStyle(
                "-fx-background-color: #059669;"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8px;"
                + "-fx-padding: 10px 18px;"
        );

        copyButton.setOnAction(
                event -> copyReceipt()
        );

        copyStatus.setStyle(
                "-fx-text-fill: #059669;"
                + "-fx-font-size: 12px;"
        );

        Label disclaimer = new Label(
                "Информационный чек. "
                + "Не является фискальным документом."
        );

        disclaimer.setWrapText(true);

        disclaimer.setStyle(
                "-fx-text-fill: #64748B;"
                + "-fx-font-size: 12px;"
        );

        return new VBox(
                8,
                copyButton,
                copyStatus,
                disclaimer
        );
    }

    private void copyReceipt() {

        ClipboardContent content =
                new ClipboardContent();

        content.putString(
                buildReceiptText()
        );

        boolean copied = Clipboard
                .getSystemClipboard()
                .setContent(content);

        copyStatus.setText(
                copied
                        ? "Чек скопирован в буфер обмена."
                        : "Не удалось скопировать чек."
        );
    }

    private String buildReceiptText() {

        StringBuilder text =
                new StringBuilder();

        text.append(receipt.storeName())
                .append("\n");

        text.append("Магазин настольных игр\n");

        text.append("================================\n");

        text.append("ИНФОРМАЦИОННЫЙ ЧЕК № ")
                .append(receipt.receiptNumber())
                .append("\n");

        text.append(receipt.getFormattedDate())
                .append("\n");

        text.append("Покупатель: ")
                .append(receipt.getCustomerLabel())
                .append("\n");

        text.append("--------------------------------\n");

        for (SaleItem item : receipt.items()) {

            text.append(item.title())
                    .append("\n");

            text.append(item.quantity())
                    .append(" × ")
                    .append(formatMoney(
                            item.unitPrice()
                    ))
                    .append(" = ")
                    .append(formatMoney(
                            item.subtotal()
                    ))
                    .append("\n\n");
        }

        text.append("--------------------------------\n");

        text.append("Позиций: ")
                .append(receipt.itemsCount())
                .append("\n");

        text.append("Товаров: ")
                .append(receipt.totalQuantity())
                .append("\n");

        text.append("ИТОГО: ")
                .append(formatMoney(
                        receipt.totalAmount()
                ))
                .append("\n");

        text.append("Способ оплаты: ")
                .append(receipt.paymentMethodName())
                .append("\n");

        text.append("Примечание: ")
                .append(receipt.getNotesLabel())
                .append("\n");

        text.append("================================\n");

        text.append("Спасибо за покупку!\n");

        text.append("До новых встреч в BoardSpace!\n");

        text.append(
                "Не является фискальным документом.\n"
        );

        return text.toString();
    }

    private static String formatMoney(
            BigDecimal amount
    ) {

        return MONEY_FORMAT.format(amount);
    }
}
