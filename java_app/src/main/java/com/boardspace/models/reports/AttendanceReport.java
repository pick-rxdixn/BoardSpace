
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record AttendanceReport(

        @JsonProperty("report_date")
        String reportDate,

        @JsonProperty("sessions_count")
        long sessionsCount,

        @JsonProperty("guests_count")
        long guestsCount

) {

    public LocalDate getDate() {

        return LocalDate.parse(reportDate);
    }

    public String getFormattedDate() {

        return getDate().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy")
        );
    }

    public String getShortDate() {

        return getDate().format(
                DateTimeFormatter.ofPattern("dd.MM")
        );
    }
}
