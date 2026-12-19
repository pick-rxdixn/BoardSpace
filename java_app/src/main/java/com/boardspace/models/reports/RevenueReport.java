
package com.boardspace.models.reports;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public record RevenueReport(

        @JsonProperty("report_date")
        String reportDate,

        @JsonProperty("sales_revenue")
        BigDecimal salesRevenue,

        @JsonProperty("sessions_revenue")
        BigDecimal sessionsRevenue,

        @JsonProperty("total_revenue")
        BigDecimal totalRevenue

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
