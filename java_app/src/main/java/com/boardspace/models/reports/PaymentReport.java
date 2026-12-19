
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record PaymentReport(

        @JsonProperty("payment_method")
        String paymentMethod,

        @JsonProperty("sales_count")
        long salesCount,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue

) {

    public String getPaymentLabel() {

        if (paymentMethod == null) {

            return "Неизвестно";
        }

        return switch (paymentMethod) {

            case "cash" ->
                    "Наличные";

            case "card" ->
                    "Банковская карта";

            case "sbp" ->
                    "СБП";

            default ->
                    paymentMethod;
        };
    }
}
