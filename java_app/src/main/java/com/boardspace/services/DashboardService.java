package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.DashboardData;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.LocalDate;
import java.util.Map;

public final class DashboardService {

    private final ApiClient apiClient;

    public DashboardService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public DashboardData getDashboard() {

        JsonNode data = apiClient.get(
                "/dashboard/statistics"
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        data,
                        DashboardData.class
                );
    }

    public JsonNode getRevenue() {

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);

        return apiClient.get(
                "/dashboard/revenue",
                Map.of(
                        "start_date", start.toString(),
                        "end_date", end.toString()
                )
        );
    }

    public JsonNode getTables() {

        return apiClient.get(
                "/tables"
        );
    }
}
