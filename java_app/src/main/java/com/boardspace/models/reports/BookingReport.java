
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record BookingReport(

        @JsonProperty("total_bookings")
        long totalBookings,

        @JsonProperty("confirmed_bookings")
        long confirmedBookings,

        @JsonProperty("completed_bookings")
        long completedBookings,

        @JsonProperty("cancelled_bookings")
        long cancelledBookings,

        @JsonProperty("cancellation_percent")
        BigDecimal cancellationPercent

) {
}
