
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record CategoryReport(

        @JsonProperty("category_id")
        int categoryId,

        String category,

        @JsonProperty("sold_quantity")
        long soldQuantity,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue

) {
}
