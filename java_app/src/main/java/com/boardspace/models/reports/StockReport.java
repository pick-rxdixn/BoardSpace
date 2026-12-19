
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record StockReport(

        @JsonProperty("game_id")
        int gameId,

        String title,

        String category,

        BigDecimal price,

        int stock,

        @JsonProperty("stock_value")
        BigDecimal stockValue,

        @JsonProperty("stock_status")
        String stockStatus

) {

    public boolean isOutOfStock() {

        return "out_of_stock".equals(
                stockStatus
        );
    }

    public boolean isLowStock() {

        return "low_stock".equals(
                stockStatus
        );
    }

    public String getStatusLabel() {

        if (stockStatus == null) {

            return "Неизвестно";
        }

        return switch (stockStatus) {

            case "out_of_stock" ->
                    "Нет в наличии";

            case "low_stock" ->
                    "Мало товара";

            case "in_stock" ->
                    "В наличии";

            default ->
                    stockStatus;
        };
    }
}
