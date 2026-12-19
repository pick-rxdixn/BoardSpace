
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TableReport(

        @JsonProperty("table_id")
        int tableId,

        @JsonProperty("table_number")
        int tableNumber,

        int capacity,

        @JsonProperty("hourly_rate")
        BigDecimal hourlyRate,

        @JsonProperty("sessions_count")
        long sessionsCount,

        @JsonProperty("guests_count")
        long guestsCount,

        @JsonProperty("total_hours")
        BigDecimal totalHours,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue,

        @JsonProperty("average_session_cost")
        BigDecimal averageSessionCost

) {

    public String getTableLabel() {

        return "Стол №" + tableNumber;
    }
}
