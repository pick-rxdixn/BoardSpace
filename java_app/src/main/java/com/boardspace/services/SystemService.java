
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.ConnectionCheckResult;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.concurrent.TimeUnit;

public final class SystemService {

    private final ApiClient apiClient;

    public SystemService(ApiClient apiClient) {

        this.apiClient = apiClient;
    }

    public boolean checkConnection() {

        JsonNode result = apiClient.get(
                "/sales/statistics"
        );

        return result != null
                && result.isObject()
                && result.has("sales_count");
    }

    public ConnectionCheckResult diagnoseConnection() {

        long startedAt = System.nanoTime();

        try {

            boolean connected = checkConnection();

            long elapsed = elapsedMillis(
                    startedAt
            );

            if (connected) {

                return ConnectionCheckResult.success(
                        elapsed
                );
            }

            return ConnectionCheckResult.failure(

                    elapsed,

                    "Сервер вернул неожиданный "
                    + "формат ответа."
            );

        } catch (Exception exception) {

            String message =
                    exception.getMessage();

            if (message == null
                    || message.isBlank()) {

                message =
                        exception.getClass()
                                .getSimpleName();
            }

            return ConnectionCheckResult.failure(

                    elapsedMillis(startedAt),

                    "Не удалось выполнить запрос: "
                    + message
            );
        }
    }

    private long elapsedMillis(
            long startedAt
    ) {

        return TimeUnit.NANOSECONDS.toMillis(

                System.nanoTime() - startedAt
        );
    }
}
