
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record GameTable(

        int id,

        @JsonProperty("table_number")
        int tableNumber,

        int capacity,

        @JsonProperty("hourly_rate")
        BigDecimal hourlyRate,

        String description,

        @JsonProperty("is_active")
        boolean active,

        String status

) {

    public String getStatusLabel() {

        if (status == null) {
            return "Неизвестно";
        }

        return switch (status) {
            case "available" -> "Свободен";
            case "occupied" -> "Занят";
            case "reserved" -> "Забронирован";
            case "unavailable" -> "Недоступен";
            default -> "Неизвестно";
        };
    }

    public boolean isAvailable() {
        return active && "available".equals(status);
    }

    @Override
    public String toString() {

        return "Стол №" + tableNumber
                + " (" + capacity + " мест)";
    }
}
