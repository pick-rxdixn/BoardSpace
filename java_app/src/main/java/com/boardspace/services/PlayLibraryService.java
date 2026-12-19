
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.AvailablePlayGame;
import com.boardspace.models.PlayGame;
import com.boardspace.models.PlayLibraryStatistics;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PlayLibraryService {

    private static final String BASE_PATH =
            "/play-library";

    private final ApiClient apiClient;

    public PlayLibraryService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<PlayGame> getPlayGames() {
        return getPlayGames("", null, false, true);
    }

    public List<PlayGame> getPlayGames(
            String search,
            Integer categoryId,
            boolean availableOnly,
            boolean activeOnly
    ) {

        Map<String, String> params =
                new HashMap<>();

        if (search != null && !search.isBlank()) {
            params.put("search", search.trim());
        }

        if (categoryId != null) {
            params.put(
                    "category_id",
                    categoryId.toString()
            );
        }

        params.put(
                "available_only",
                String.valueOf(availableOnly)
        );

        params.put(
                "active_only",
                String.valueOf(activeOnly)
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(BASE_PATH, params),
                        new TypeReference<List<PlayGame>>() {}
                );
    }

    public PlayGame getPlayGame(int playGameId) {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/" + playGameId
                        ),
                        PlayGame.class
                );
    }

    public PlayLibraryStatistics getStatistics() {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/statistics"
                        ),
                        PlayLibraryStatistics.class
                );
    }

    public List<AvailablePlayGame> getAvailableGames() {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/available-games"
                        ),
                        new TypeReference<List<AvailablePlayGame>>() {}
                );
    }

    public void addPlayGame(
            int gameId,
            int quantity,
            int unavailableQuantity,
            String notes
    ) {

        if (gameId <= 0) {
            throw new IllegalArgumentException(
                    "Необходимо выбрать игру."
            );
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Количество не может быть отрицательным."
            );
        }

        if (unavailableQuantity < 0
                || unavailableQuantity > quantity) {

            throw new IllegalArgumentException(
                    "Некорректное количество "
                    + "недоступных экземпляров."
            );
        }

        Map<String, Object> data =
                new HashMap<>();

        data.put("game_id", gameId);
        data.put("quantity", quantity);

        data.put(
                "unavailable_quantity",
                unavailableQuantity
        );

        data.put("notes", normalizeNotes(notes));

        apiClient.post(BASE_PATH, data);
    }

    public void increaseQuantity(
            int playGameId,
            int amount
    ) {

        validateAmount(amount);

        apiClient.patch(
                gamePath(playGameId) + "/increase",
                Map.of("amount", amount)
        );
    }

    public void decreaseQuantity(
            int playGameId,
            int amount,
            boolean fromUnavailable
    ) {

        validateAmount(amount);

        apiClient.patch(
                gamePath(playGameId) + "/decrease",
                Map.of(
                        "amount", amount,
                        "from_unavailable", fromUnavailable
                )
        );
    }

    public void makeUnavailable(
            int playGameId,
            int amount
    ) {

        validateAmount(amount);

        apiClient.patch(
                gamePath(playGameId) + "/unavailable",
                Map.of("amount", amount)
        );
    }

    public void restoreQuantity(
            int playGameId,
            int amount
    ) {

        validateAmount(amount);

        apiClient.patch(
                gamePath(playGameId) + "/restore",
                Map.of("amount", amount)
        );
    }

    public void updateNotes(
            int playGameId,
            String notes
    ) {

        Map<String, Object> data =
                new HashMap<>();

        data.put("notes", normalizeNotes(notes));

        apiClient.patch(
                gamePath(playGameId) + "/notes",
                data
        );
    }

    public void activatePlayGame(int playGameId) {

        apiClient.patch(
                gamePath(playGameId) + "/activate",
                Map.of()
        );
    }

    public void deactivatePlayGame(int playGameId) {

        apiClient.patch(
                gamePath(playGameId) + "/deactivate",
                Map.of()
        );
    }

    private String gamePath(int playGameId) {

        return BASE_PATH + "/" + playGameId;
    }

    private void validateAmount(int amount) {

        if (amount <= 0) {

            throw new IllegalArgumentException(
                    "Количество должно быть больше нуля."
            );
        }
    }

    private String normalizeNotes(String notes) {

        return notes == null || notes.isBlank()
                ? null
                : notes.trim();
    }
}
