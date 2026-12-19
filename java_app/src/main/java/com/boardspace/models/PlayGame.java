
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PlayGame(

        int id,

        @JsonProperty("game_id")
        int gameId,

        String title,

        String category,

        @JsonProperty("category_id")
        int categoryId,

        @JsonProperty("min_players")
        int minPlayers,

        @JsonProperty("max_players")
        int maxPlayers,

        @JsonProperty("min_age")
        int minAge,

        @JsonProperty("duration_minutes")
        int durationMinutes,

        int quantity,

        @JsonProperty("unavailable_quantity")
        int unavailableQuantity,

        @JsonProperty("available_quantity")
        int availableQuantity,

        String notes,

        @JsonProperty("is_active")
        boolean active

) {

    public String getPlayersRange() {

        if (minPlayers == maxPlayers) {
            return String.valueOf(minPlayers);
        }

        return minPlayers + "–" + maxPlayers;
    }

    public String getAgeLabel() {

        return minAge + "+";
    }

    public String getDurationLabel() {

        return durationMinutes + " мин.";
    }

    public String getNotesLabel() {

        return notes == null || notes.isBlank()
                ? "—"
                : notes;
    }

    public boolean isAvailable() {

        return active && availableQuantity > 0;
    }

    public boolean hasUnavailableCopies() {

        return unavailableQuantity > 0;
    }

    public double getAvailabilityPercent() {

        if (quantity == 0) {
            return 0;
        }

        return availableQuantity * 100.0
                / quantity;
    }

    public String getStatusLabel() {

        if (!active) {
            return "В архиве";
        }

        if (availableQuantity == 0) {
            return "Недоступна";
        }

        if (unavailableQuantity > 0) {
            return "Частично доступна";
        }

        return "Доступна";
    }

    @Override
    public String toString() {

        return title;
    }
}
