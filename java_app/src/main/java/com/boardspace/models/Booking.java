
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public record Booking(

        int id,

        @JsonProperty("customer_id")
        int customerId,

        @JsonProperty("table_id")
        int tableId,

        @JsonProperty("start_at")
        String startAt,

        @JsonProperty("end_at")
        String endAt,

        @JsonProperty("guest_count")
        int guestCount,

        String status,

        String notes,

        @JsonProperty("created_at")
        String createdAt,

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

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm"
            );

    public OffsetDateTime getStartDateTime() {

        return OffsetDateTime.parse(startAt);
    }

    public OffsetDateTime getEndDateTime() {

        return OffsetDateTime.parse(endAt);
    }

    public String getFormattedStart() {

        return getStartDateTime().format(FORMATTER);
    }

    public String getFormattedEnd() {

        return getEndDateTime().format(FORMATTER);
    }

    public boolean isConfirmed() {

        return "confirmed".equals(status);
    }

    public boolean isCompleted() {

        return "completed".equals(status);
    }

    public boolean isCancelled() {

        return "cancelled".equals(status);
    }

    public boolean isExpired() {

        return isConfirmed()
                && !getEndDateTime().isAfter(
                        OffsetDateTime.now()
                );
    }

    public boolean isUpcoming() {

        return isConfirmed()
                && getStartDateTime().isAfter(
                        OffsetDateTime.now()
                );
    }

    public boolean isCurrent() {

        OffsetDateTime now = OffsetDateTime.now();

        return isConfirmed()
                && !getStartDateTime().isAfter(now)
                && getEndDateTime().isAfter(now);
    }

    public String getStatusLabel() {

        if (isCancelled()) {
            return "Отменено";
        }

        if (isCompleted()) {
            return "Завершено";
        }

        if (isExpired()) {
            return "Просрочено";
        }

        if (isCurrent()) {
            return "Текущее";
        }

        if (isUpcoming()) {
            return "Предстоящее";
        }

        if (isConfirmed()) {
            return "Подтверждено";
        }

        return status;
    }

    public String getTableLabel() {

        return "Стол №" + tableNumber;
    }

    public String getNotesLabel() {

        return notes == null || notes.isBlank()
                ? "—"
                : notes;
    }

    @Override
    public String toString() {

        return "Бронирование №" + id
                + " — " + customerName;
    }
}
