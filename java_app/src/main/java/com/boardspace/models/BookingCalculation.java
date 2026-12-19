
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record BookingCalculation(

        @JsonProperty("table_id")
        int tableId,

        @JsonProperty("table_number")
        int tableNumber,

        @JsonProperty("hourly_rate")
        BigDecimal hourlyRate,

        @JsonProperty("start_at")
        String startAt,

        @JsonProperty("end_at")
        String endAt,

        @JsonProperty("guest_count")
        int guestCount,

        @JsonProperty("estimated_cost")
        BigDecimal estimatedCost

) {
}
