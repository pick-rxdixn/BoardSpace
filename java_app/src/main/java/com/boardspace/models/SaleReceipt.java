
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record SaleReceipt(

        @JsonProperty("store_name")
        String storeName,

        @JsonProperty("receipt_number")
        int receiptNumber,

        @JsonProperty("sold_at")
        String soldAt,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("payment_method")
        String paymentMethod,

        @JsonProperty("payment_method_name")
        String paymentMethodName,

        List<SaleItem> items,

        @JsonProperty("items_count")
        int itemsCount,

        @JsonProperty("total_quantity")
        int totalQuantity,

        @JsonProperty("total_amount")
        BigDecimal totalAmount,

        String notes

) {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm"
            );

    public String getFormattedDate() {

        return OffsetDateTime.parse(soldAt)
                .atZoneSameInstant(
                        ZoneId.of("Europe/Moscow")
                )
                .format(DATE_FORMAT);
    }

    public String getCustomerLabel() {

        return customerName == null
                || customerName.isBlank()
                ? "Без регистрации"
                : customerName;
    }

    public String getNotesLabel() {

        return notes == null || notes.isBlank()
                ? "—"
                : notes;
    }
}
