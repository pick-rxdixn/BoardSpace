
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record SellableProduct(

        int id,

        String title,

        String category,

        @JsonProperty("category_id")
        int categoryId,

        BigDecimal price,

        int stock

) {

    public boolean isInStock() {
        return stock > 0;
    }

    @Override
    public String toString() {
        return title;
    }
}
