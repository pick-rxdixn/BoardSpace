
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public record GameSession(

        int id,

        @JsonProperty("booking_id")
        Integer bookingId,

        @JsonProperty("customer_id")
        Integer customerId,

        @JsonProperty("table_id")
        int tableId,

        @JsonProperty("guest_count")
        int guestCount,

        @JsonProperty("start_at")
        String startAt,

        @JsonProperty("end_at")
        String endAt,

        @JsonProperty("hourly_rate")
        BigDecimal hourlyRate,

        BigDecimal total,

        String status,

        @JsonProperty("created_at")
        String createdAt,

        @JsonProperty("table_number")
        int tableNumber,

        int capacity,

        @JsonProperty("customer_name")
        String customerName,

        @JsonProperty("duration_minutes")
        BigDecimal durationMinutes,

        @JsonProperty("current_cost")
        BigDecimal currentCost

) {

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm"
            );

    public boolean isActive() {

        return "active".equals(status);
    }

    public boolean isCompleted() {

        return "completed".equals(status);
    }

    public boolean isFromBooking() {

        return bookingId != null;
    }

    public OffsetDateTime getStartDateTime() {

        return OffsetDateTime.parse(startAt);
    }

    public OffsetDateTime getEndDateTime() {

        return endAt == null
                ? null
                : OffsetDateTime.parse(endAt);
    }

    public String getFormattedStart() {

        return getStartDateTime()
                .atZoneSameInstant(STORE_ZONE)
                .format(FORMATTER);
    }

    public String getFormattedEnd() {

        OffsetDateTime end = getEndDateTime();

        return end == null
                ? "—"
                : end.atZoneSameInstant(STORE_ZONE)
                        .format(FORMATTER);
    }

    public String getCustomerLabel() {

        return customerName == null
                || customerName.isBlank()
                ? "Без регистрации"
                : customerName;
    }

    public String getTableLabel() {

        return "Стол №" + tableNumber;
    }

    public String getStatusLabel() {

        return switch (status) {

            case "active" -> "Активна";

            case "completed" -> "Завершена";

            default -> status;
        };
    }

    public String getSourceLabel() {

        return isFromBooking()
                ? "По бронированию №" + bookingId
                : "Без бронирования";
    }

    public long getElapsedSeconds() {

        OffsetDateTime end = isActive()
                ? OffsetDateTime.now()
                : getEndDateTime();

        if (end == null) {
            return 0;
        }

        return Math.max(
                0,
                Duration.between(
                        getStartDateTime(),
                        end
                ).getSeconds()
        );
    }

    public String getDurationLabel() {

        long seconds = getElapsedSeconds();

        long hours = seconds / 3600;

        long minutes =
                (seconds % 3600) / 60;

        long remainingSeconds =
                seconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                remainingSeconds
        );
    }

    public BigDecimal getLiveCost() {

        if (isCompleted()) {

            return total == null
                    ? BigDecimal.ZERO
                    : total;
        }

        return hourlyRate

                .multiply(
                        BigDecimal.valueOf(
                                getElapsedSeconds()
                        )
                )

                .divide(
                        BigDecimal.valueOf(3600),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    public String getFormattedCost() {

        return getLiveCost()
                .setScale(
                        2,
                        RoundingMode.HALF_UP
                )
                .toPlainString()
                .replace(".", ",")
                + " ₽";
    }

    @Override
    public String toString() {

        return "Сессия №" + id
                + " — стол №" + tableNumber;
    }
}
