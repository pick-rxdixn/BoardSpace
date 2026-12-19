
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.Booking;
import com.boardspace.models.BookingCalculation;
import com.boardspace.models.BookingStatistics;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BookingService {

    private final ApiClient apiClient;

    public BookingService(ApiClient apiClient) {

        this.apiClient = apiClient;
    }

    public List<Booking> getBookings(
            String search,
            String status
    ) {

        return getBookings(
                search,
                status,
                null,
                null,
                null
        );
    }

    public List<Booking> getBookings(
            String search,
            String status,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            Integer tableId
    ) {

        Map<String, String> params =
                new HashMap<>();

        if (search != null && !search.isBlank()) {

            params.put(
                    "search",
                    search.trim()
            );
        }

        if (status != null && !status.isBlank()) {

            params.put("status", status);
        }

        if (startAt != null) {

            params.put(
                    "start_at",
                    startAt.toString()
            );
        }

        if (endAt != null) {

            params.put(
                    "end_at",
                    endAt.toString()
            );
        }

        if (tableId != null) {

            params.put(
                    "table_id",
                    tableId.toString()
            );
        }

        JsonNode data = apiClient.get(
                "/bookings",
                params
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        new TypeReference<List<Booking>>() {}
                );
    }

    public Booking getBooking(int id) {

        JsonNode data = apiClient.get(
                "/bookings/" + id
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        Booking.class
                );
    }

    public void addBooking(
            Map<String, Object> data
    ) {

        apiClient.post(
                "/bookings",
                data
        );
    }

    public void updateBooking(
            int id,
            Map<String, Object> data
    ) {

        apiClient.put(
                "/bookings/" + id,
                data
        );
    }

    public void cancelBooking(int id) {

        apiClient.patch(
                "/bookings/" + id + "/cancel",
                Map.of()
        );
    }

    public BookingStatistics getStatistics() {

        JsonNode data = apiClient.get(
                "/bookings/statistics"
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        BookingStatistics.class
                );
    }

    public BookingCalculation calculateBooking(
            int tableId,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            int guestCount
    ) {

        Map<String, Object> body =
                new HashMap<>();

        body.put(
                "table_id",
                tableId
        );

        body.put(
                "start_at",
                startAt.toString()
        );

        body.put(
                "end_at",
                endAt.toString()
        );

        body.put(
                "guest_count",
                guestCount
        );

        JsonNode data = apiClient.post(
                "/bookings/calculate",
                body
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        BookingCalculation.class
                );
    }

    public JsonNode checkAvailability(
            int tableId,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            int guestCount,
            Integer excludeBookingId
    ) {

        Map<String, String> params =
                new HashMap<>();

        params.put(
                "start_at",
                startAt.toString()
        );

        params.put(
                "end_at",
                endAt.toString()
        );

        params.put(
                "guest_count",
                String.valueOf(guestCount)
        );

        if (excludeBookingId != null) {

            params.put(
                    "exclude_booking_id",
                    excludeBookingId.toString()
            );
        }

        return apiClient.get(
                "/tables/" + tableId + "/availability",
                params
        );
    }
}
