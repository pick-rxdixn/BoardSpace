
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record DashboardData(

        @JsonProperty("games_count")
        int gamesCount,

        @JsonProperty("stock_quantity")
        int stockQuantity,

        @JsonProperty("customers_count")
        int customersCount,

        @JsonProperty("tables_count")
        int tablesCount,

        @JsonProperty("occupied_tables")
        int occupiedTables,

        @JsonProperty("upcoming_bookings")
        int upcomingBookings,

        @JsonProperty("today_sales")
        int todaySales,

        @JsonProperty("today_sales_revenue")
        BigDecimal todaySalesRevenue,

        @JsonProperty("today_sessions_revenue")
        BigDecimal todaySessionsRevenue,

        @JsonProperty("low_stock_games")
        int lowStockGames,

        @JsonProperty("available_play_games")
        int availablePlayGames,

        @JsonProperty("today_total_revenue")
        BigDecimal todayTotalRevenue

) {
}
