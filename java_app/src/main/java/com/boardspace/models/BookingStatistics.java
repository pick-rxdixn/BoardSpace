
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BookingStatistics(

        @JsonProperty("total_bookings")
        int totalBookings,

        @JsonProperty("confirmed_bookings")
        int confirmedBookings,

        @JsonProperty("completed_bookings")
        int completedBookings,

        @JsonProperty("cancelled_bookings")
        int cancelledBookings,

        @JsonProperty("upcoming_bookings")
        int upcomingBookings,

        @JsonProperty("current_bookings")
        int currentBookings,

        @JsonProperty("expired_bookings")
        int expiredBookings

) {
}
