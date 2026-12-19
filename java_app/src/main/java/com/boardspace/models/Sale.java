
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record Sale(

        int id,

        @JsonProperty("customer_id")
        Integer customerId,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("sold_at")
        String soldAt,

        @JsonProperty("payment_method")
        String paymentMethod,

        @JsonProperty("items_count")
        int itemsCount,

        @JsonProperty("total_quantity")
        int totalQuantity,

        @JsonProperty("total_amount")
        BigDecimal totalAmount,

        String notes

) {

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm"
            );

    public OffsetDateTime getSaleDateTime() {

        return OffsetDateTime.parse(soldAt);
    }

    public String getFormattedDate() {

        return getSaleDateTime()
                .atZoneSameInstant(STORE_ZONE)
                .format(DATE_FORMAT);
    }

    public boolean isGuestSale() {

        return customerId == null;
    }

    public String getCustomerLabel() {

        if (isGuestSale()
                || customerName == null
                || customerName.isBlank()) {

            return "Без регистрации";
        }

        return customerName;
    }

    public String getPaymentLabel() {

        return PaymentMethod
                .fromCode(paymentMethod)
                .getTitle();
    }

    public String getNotesLabel() {

        return notes == null || notes.isBlank()
                ? "—"
                : notes;
    }

    @Override
    public String toString() {

        return "Продажа №" + id;
    }
}
