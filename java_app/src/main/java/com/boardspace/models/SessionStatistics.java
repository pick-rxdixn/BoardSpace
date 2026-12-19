
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record SessionStatistics(

        @JsonProperty("total_sessions")
        int totalSessions,

        @JsonProperty("active_sessions")
        int activeSessions,

        @JsonProperty("completed_sessions")
        int completedSessions,

        @JsonProperty("current_guests")
        int currentGuests,

        @JsonProperty("total_guests")
        int totalGuests,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue,

        @JsonProperty("total_hours")
        BigDecimal totalHours,

        @JsonProperty("average_session_cost")
        BigDecimal averageSessionCost

) {
}
