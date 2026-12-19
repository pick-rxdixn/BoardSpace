
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.Game;
import com.boardspace.models.Category;

import com.fasterxml.jackson.core.type.TypeReference;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public final class CatalogService {

    private final ApiClient apiClient;

    public CatalogService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Category> getCategories() {

        return apiClient.getObjectMapper().convertValue(
                apiClient.get("/categories"),
                new TypeReference<List<Category>>() {}
        );
    }

    public List<Game> getGames(
            String search,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean activeOnly
    ) {

        Map<String, String> params = new HashMap<>();

        if (search != null && !search.isBlank()) {
            params.put("search", search.trim());
        }

        if (categoryId != null) {
            params.put("category_id", categoryId.toString());
        }

        if (minPrice != null) {
            params.put("min_price", minPrice.toPlainString());
        }

        if (maxPrice != null) {
            params.put("max_price", maxPrice.toPlainString());
        }

        params.put(
                "active_only",
                String.valueOf(activeOnly)
        );

        return apiClient.getObjectMapper().convertValue(
                apiClient.get("/games", params),
                new TypeReference<List<Game>>() {}
        );
    }

    public Game getGame(int gameId) {

        return apiClient.getObjectMapper().convertValue(
                apiClient.get("/games/" + gameId),
                Game.class
        );
    }

    public void addGame(Map<String, Object> data) {
        apiClient.post("/games", data);
    }

    public void updateGame(
            int gameId,
            Map<String, Object> data
    ) {
        apiClient.put("/games/" + gameId, data);
    }

    public void changeStock(
            int gameId,
            int quantityChange
    ) {

        apiClient.patch(
                "/games/" + gameId + "/stock",
                Map.of("quantity_change", quantityChange)
        );
    }

    public void activateGame(int gameId) {

        apiClient.patch(
                "/games/" + gameId + "/activate",
                Map.of()
        );
    }

    public void deactivateGame(int gameId) {

        apiClient.patch(
                "/games/" + gameId + "/deactivate",
                Map.of()
        );
    }
}
