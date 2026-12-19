
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Booking(

        int id,

        @JsonProperty("customer_id")
        int customerId,

        @JsonProperty("table_id")
        int tableId,

        @JsonProperty("start_at")
        OffsetDateTime startAt,

        @JsonProperty("end_at")
        OffsetDateTime endAt,

        @JsonProperty("guest_count")
        int guestCount,

        String status,

        String notes,

        @JsonProperty("created_at")
        OffsetDateTime createdAt,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("customer_phone")
        String customerPhone,

        @JsonProperty("table_number")
        int tableNumber,

        int capacity,

        @JsonProperty("hourly_rate")
        BigDecimal hourlyRate,

        @JsonProperty("estimated_cost")
        BigDecimal estimatedCost

) {

    public String getStatusLabel() {

        if (status == null) {
            return "Неизвестно";
        }

        return switch (status) {

            case "confirmed" ->
                    endAt != null
                            && !endAt.isAfter(OffsetDateTime.now())
                            ? "Просрочено"
                            : "Подтверждено";

            case "completed" -> "Завершено";

            case "cancelled" -> "Отменено";

            default -> "Неизвестно";
        };
    }

    public boolean isConfirmed() {
        return "confirmed".equals(status);
    }

    public boolean isUpcoming() {

        return isConfirmed()
                && startAt != null
                && startAt.isAfter(OffsetDateTime.now());
    }
}
