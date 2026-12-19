
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record CartPreview(

        List<CartPreviewItem> items,

        @JsonProperty("items_count")
        int itemsCount,

        @JsonProperty("total_quantity")
        int totalQuantity,

        @JsonProperty("total_amount")
        BigDecimal totalAmount

) {
}
