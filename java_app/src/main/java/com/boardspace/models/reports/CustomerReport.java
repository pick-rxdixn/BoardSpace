
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record CustomerReport(

        @JsonProperty("customer_id")
        int customerId,

        @JsonProperty("full_name")
        String fullName,

        @JsonProperty("is_active")
        boolean active,

        @JsonProperty("sales_count")
        long salesCount,

        @JsonProperty("purchases_total")
        BigDecimal purchasesTotal,

        @JsonProperty("sessions_count")
        long sessionsCount,

        @JsonProperty("sessions_total")
        BigDecimal sessionsTotal,

        @JsonProperty("total_spent")
        BigDecimal totalSpent

) {

    public String getStatusLabel() {

        return active
                ? "Активен"
                : "В архиве";
    }

    public long getTotalActivities() {

        return salesCount + sessionsCount;
    }
}
