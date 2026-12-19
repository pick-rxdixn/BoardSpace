
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record TopGameReport(

        @JsonProperty("game_id")
        int gameId,

        String title,

        String category,

        @JsonProperty("sold_quantity")
        long soldQuantity,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue,

        @JsonProperty("sales_count")
        long salesCount

) {
}
