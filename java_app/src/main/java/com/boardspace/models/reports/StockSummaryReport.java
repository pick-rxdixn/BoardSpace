
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record StockSummaryReport(

        @JsonProperty("games_count")
        long gamesCount,

        @JsonProperty("total_stock")
        long totalStock,

        @JsonProperty("total_stock_value")
        BigDecimal totalStockValue,

        @JsonProperty("out_of_stock_count")
        long outOfStockCount,

        @JsonProperty("low_stock_count")
        long lowStockCount

) {

    public long getInStockCount() {

        return Math.max(
                0,
                gamesCount
                        - outOfStockCount
                        - lowStockCount
        );
    }

    public long getProblemGamesCount() {

        return outOfStockCount
                + lowStockCount;
    }
}
