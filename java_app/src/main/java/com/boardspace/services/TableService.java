
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.GameTable;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

public final class TableService {

    private final ApiClient apiClient;

    public TableService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<GameTable> getTables() {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get("/tables"),
                        new TypeReference<List<GameTable>>() {}
                );
    }

    public GameTable getTable(int tableId) {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get("/tables/" + tableId),
                        GameTable.class
                );
    }
}
