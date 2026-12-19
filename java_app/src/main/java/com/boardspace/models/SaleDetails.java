
package com.boardspace.models;

import java.util.List;
import java.util.Objects;

public record SaleDetails(

        Sale sale,

        List<SaleItem> items

) {

    public SaleDetails {

        Objects.requireNonNull(sale);

        items = List.copyOf(items);
    }
}
