
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record PlayLibraryStatistics(

        @JsonProperty("games_count")
        int gamesCount,

        @JsonProperty("total_quantity")
        int totalQuantity,

        @JsonProperty("available_quantity")
        int availableQuantity,

        @JsonProperty("unavailable_quantity")
        int unavailableQuantity,

        @JsonProperty("available_games")
        int availableGames,

        @JsonProperty("damaged_games")
        int damagedGames,

        @JsonProperty("unavailable_games")
        int unavailableGames,

        @JsonProperty("availability_percent")
        BigDecimal availabilityPercent

) {
}
