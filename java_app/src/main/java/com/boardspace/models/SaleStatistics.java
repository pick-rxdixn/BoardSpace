
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record SaleStatistics(

        @JsonProperty("sales_count")
        long salesCount,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue,

        @JsonProperty("total_quantity")
        long totalQuantity,

        @JsonProperty("average_check")
        BigDecimal averageCheck,

        @JsonProperty("maximum_check")
        BigDecimal maximumCheck,

        @JsonProperty("registered_customer_sales")
        long registeredCustomerSales,

        @JsonProperty("guest_sales")
        long guestSales

) {

    public double getRegisteredSalesPercent() {

        if (salesCount == 0) {
            return 0;
        }

        return registeredCustomerSales
                * 100.0 / salesCount;
    }

    public double getGuestSalesPercent() {

        if (salesCount == 0) {
            return 0;
        }

        return guestSales
                * 100.0 / salesCount;
    }
}
