
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.GameSession;
import com.boardspace.models.SessionStatistics;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SessionService {

    private final ApiClient apiClient;

    public SessionService(ApiClient apiClient) {

        this.apiClient = apiClient;
    }

    public List<GameSession> getSessions(
            String search,
            String status
    ) {

        return getSessions(
                search,
                status,
                null,
                null,
                null
        );
    }

    public List<GameSession> getSessions(
            String search,
            String status,
            Integer tableId,
            OffsetDateTime startAt,
            OffsetDateTime endAt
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

            params.put(
                    "status",
                    status
            );
        }

        if (tableId != null) {

            params.put(
                    "table_id",
                    tableId.toString()
            );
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

        JsonNode data = apiClient.get(
                "/sessions",
                params
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        new TypeReference<List<GameSession>>() {}
                );
    }

    public List<GameSession> getActiveSessions() {

        JsonNode data = apiClient.get(
                "/sessions/active"
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        new TypeReference<List<GameSession>>() {}
                );
    }

    public GameSession getSession(int id) {

        JsonNode data = apiClient.get(
                "/sessions/" + id
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        GameSession.class
                );
    }

    public SessionStatistics getStatistics() {

        JsonNode data = apiClient.get(
                "/sessions/statistics"
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        SessionStatistics.class
                );
    }

    public JsonNode getCurrentCost(int sessionId) {

        return apiClient.get(
                "/sessions/"
                        + sessionId
                        + "/cost"
        );
    }

    public JsonNode getNextBooking(int tableId) {

        return apiClient.get(
                "/sessions/next-booking/"
                        + tableId
        );
    }

    public JsonNode startSession(
            int tableId,
            int guestCount,
            Integer customerId
    ) {

        Map<String, Object> body =
                new HashMap<>();

        body.put(
                "table_id",
                tableId
        );

        body.put(
                "guest_count",
                guestCount
        );

        if (customerId != null) {

            body.put(
                    "customer_id",
                    customerId
            );
        }

        return apiClient.post(
                "/sessions/start",
                body
        );
    }

    public JsonNode startSessionFromBooking(
            int bookingId
    ) {

        return apiClient.post(
                "/sessions/from-booking/"
                        + bookingId,
                Map.of()
        );
    }

    public JsonNode finishSession(
            int sessionId
    ) {

        return apiClient.patch(
                "/sessions/"
                        + sessionId
                        + "/finish",
                Map.of()
        );
    }
}
