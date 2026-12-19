
package com.boardspace.models.reports;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

public record ReportPeriod(
        LocalDate startDate,
        LocalDate endDate
) {

    private static final ZoneId STORE_ZONE =
            ZoneId.of("Europe/Moscow");

    public ReportPeriod {

        if (startDate != null
                && endDate != null
                && endDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "Дата окончания не может "
                    + "быть раньше даты начала."
            );
        }
    }

    public static ReportPeriod today() {

        LocalDate today =
                LocalDate.now(STORE_ZONE);

        return new ReportPeriod(today, today);
    }

    public static ReportPeriod lastSevenDays() {

        LocalDate today =
                LocalDate.now(STORE_ZONE);

        return new ReportPeriod(
                today.minusDays(6),
                today
        );
    }

    public static ReportPeriod lastThirtyDays() {

        LocalDate today =
                LocalDate.now(STORE_ZONE);

        return new ReportPeriod(
                today.minusDays(29),
                today
        );
    }

    public static ReportPeriod currentMonth() {

        LocalDate today =
                LocalDate.now(STORE_ZONE);

        return new ReportPeriod(
                today.withDayOfMonth(1),
                today
        );
    }

    public static ReportPeriod allTime() {

        return new ReportPeriod(null, null);
    }

    public Map<String, String> toQueryParameters() {

        Map<String, String> parameters =
                new HashMap<>();

        if (startDate != null) {

            parameters.put(
                    "start_date",
                    startDate.toString()
            );
        }

        if (endDate != null) {

            parameters.put(
                    "end_date",
                    endDate.toString()
            );
        }

        return parameters;
    }
}
