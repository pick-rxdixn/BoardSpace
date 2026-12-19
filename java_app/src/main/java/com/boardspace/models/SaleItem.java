
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record SaleItem(

        int id,

        @JsonProperty("sale_id")
        int saleId,

        @JsonProperty("game_id")
        int gameId,

        String title,

        int quantity,

        @JsonProperty("unit_price")
        BigDecimal unitPrice,

        BigDecimal subtotal

) {
}
