
package com.boardspace.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record ConnectionCheckResult(

        boolean connected,

        long responseTimeMs,

        String message,

        LocalDateTime checkedAt

) {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy HH:mm:ss"
            );

    public static ConnectionCheckResult success(
            long responseTimeMs
    ) {

        return new ConnectionCheckResult(

                true,

                responseTimeMs,

                "Сервер доступен",

                LocalDateTime.now()
        );
    }

    public static ConnectionCheckResult failure(
            long responseTimeMs,
            String message
    ) {

        return new ConnectionCheckResult(

                false,

                responseTimeMs,

                message,

                LocalDateTime.now()
        );
    }

    public String getStatusLabel() {

        return connected
                ? "Подключено"
                : "Нет подключения";
    }

    public String getResponseTimeLabel() {

        return connected
                ? responseTimeMs + " мс"
                : "—";
    }

    public String getFormattedCheckedAt() {

        return checkedAt == null
                ? "—"
                : checkedAt.format(FORMATTER);
    }
}
