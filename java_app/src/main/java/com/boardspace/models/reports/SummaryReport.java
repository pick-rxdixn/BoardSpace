
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record SummaryReport(

        @JsonProperty("sales_count")
        long salesCount,

        @JsonProperty("sales_revenue")
        BigDecimal salesRevenue,

        @JsonProperty("sold_quantity")
        long soldQuantity,

        @JsonProperty("average_check")
        BigDecimal averageCheck,

        @JsonProperty("sessions_count")
        long sessionsCount,

        @JsonProperty("sessions_revenue")
        BigDecimal sessionsRevenue,

        @JsonProperty("guests_count")
        long guestsCount,

        @JsonProperty("average_session_cost")
        BigDecimal averageSessionCost,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue

) {

    public BigDecimal getSalesPercent() {

        return calculatePercent(salesRevenue);
    }

    public BigDecimal getSessionsPercent() {

        return calculatePercent(sessionsRevenue);
    }

    private BigDecimal calculatePercent(
            BigDecimal amount
    ) {

        if (totalRevenue == null
                || totalRevenue.signum() == 0
                || amount == null) {

            return BigDecimal.ZERO;
        }

        return amount
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        totalRevenue,
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
