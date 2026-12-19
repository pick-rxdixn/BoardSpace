package com.boardspace.services;

import com.boardspace.api.ApiClient;

import com.fasterxml.jackson.databind.JsonNode;

public final class SystemService {

    private final ApiClient apiClient;

    public SystemService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public boolean checkConnection() {

        JsonNode result = apiClient.get(
                "/sales/statistics"
        );

        return result.isObject()
                && result.has("sales_count");
    }
}