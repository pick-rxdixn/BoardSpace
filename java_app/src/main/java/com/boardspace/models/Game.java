
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record Game(

        int id,

        String title,

        String publisher,

        String description,

        @JsonProperty("category_id")
        int categoryId,

        @JsonProperty("category_name")
        String categoryName,

        @JsonProperty("min_players")
        int minPlayers,

        @JsonProperty("max_players")
        int maxPlayers,

        @JsonProperty("min_age")
        int minAge,

        @JsonProperty("duration_minutes")
        int durationMinutes,

        BigDecimal price,

        int stock,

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

    public String getStatusLabel() {
        return active ? "Активна" : "В архиве";
    }

    public boolean isInStock() {
        return stock > 0;
    }

    @Override
    public String toString() {
        return title;
    }
}
