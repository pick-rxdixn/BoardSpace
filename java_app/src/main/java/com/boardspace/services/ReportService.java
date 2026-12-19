
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.reports.*;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class ReportService {

    private final ApiClient apiClient;

    private static final Set<String> REPORT_TYPES =
            Set.of(
                    "revenue",
                    "summary",
                    "top-games",
                    "categories",
                    "payments",
                    "attendance",
                    "tables",
                    "bookings",
                    "customers",
                    "stock",
                    "stock-summary"
            );

    public ReportService(ApiClient apiClient) {

        this.apiClient = Objects.requireNonNull(
                apiClient
        );
    }

    // ==========================
    // FINANCIAL REPORTS
    // ==========================

    public List<RevenueReport> getRevenue(
            ReportPeriod period
    ) {

        return getList(
                "/reports/revenue",
                period.toQueryParameters(),
                new TypeReference<List<RevenueReport>>() {}
        );
    }

    public SummaryReport getSummary(
            ReportPeriod period
    ) {

        return getObject(
                "/reports/summary",
                period.toQueryParameters(),
                SummaryReport.class
        );
    }

    public List<PaymentReport> getPayments(
            ReportPeriod period
    ) {

        return getList(
                "/reports/payments",
                period.toQueryParameters(),
                new TypeReference<List<PaymentReport>>() {}
        );
    }

    // ==========================
    // PRODUCT REPORTS
    // ==========================

    public List<TopGameReport> getTopGames(
            ReportPeriod period
    ) {

        return getTopGames(period, 10);
    }

    public List<TopGameReport> getTopGames(
            ReportPeriod period,
            int limit
    ) {

        if (limit < 1 || limit > 100) {

            throw new IllegalArgumentException(
                    "Количество игр должно быть "
                    + "от 1 до 100."
            );
        }

        Map<String, String> parameters =
                new HashMap<>(
                        period.toQueryParameters()
                );

        parameters.put(
                "limit",
                String.valueOf(limit)
        );

        return getList(
                "/reports/top-games",
                parameters,
                new TypeReference<List<TopGameReport>>() {}
        );
    }

    public List<CategoryReport> getCategories(
            ReportPeriod period
    ) {

        return getList(
                "/reports/categories",
                period.toQueryParameters(),
                new TypeReference<List<CategoryReport>>() {}
        );
    }

    public List<StockReport> getStock() {

        return getList(
                "/reports/stock",
                Map.of(),
                new TypeReference<List<StockReport>>() {}
        );
    }

    public StockSummaryReport getStockSummary() {

        return getObject(
                "/reports/stock-summary",
                Map.of(),
                StockSummaryReport.class
        );
    }

    // ==========================
    // GAME ZONE REPORTS
    // ==========================

    public List<AttendanceReport> getAttendance(
            ReportPeriod period
    ) {

        return getList(
                "/reports/attendance",
                period.toQueryParameters(),
                new TypeReference<List<AttendanceReport>>() {}
        );
    }

    public List<TableReport> getTables(
            ReportPeriod period
    ) {

        return getList(
                "/reports/tables",
                period.toQueryParameters(),
                new TypeReference<List<TableReport>>() {}
        );
    }

    // ==========================
    // CUSTOMER REPORTS
    // ==========================

    public List<CustomerReport> getCustomers(
            ReportPeriod period
    ) {

        return getList(
                "/reports/customers",
                period.toQueryParameters(),
                new TypeReference<List<CustomerReport>>() {}
        );
    }

    // ==========================
    // BOOKING REPORTS
    // ==========================

    public BookingReport getBookings(
            ReportPeriod period
    ) {

        return getObject(
                "/reports/bookings",
                period.toQueryParameters(),
                BookingReport.class
        );
    }

    // ==========================
    // CSV EXPORT
    // ==========================

    public byte[] exportReport(
            String reportType,
            ReportPeriod period
    ) {

        if (reportType == null
                || !REPORT_TYPES.contains(reportType)) {

            throw new IllegalArgumentException(
                    "Неизвестный тип отчёта: "
                    + reportType
            );
        }

        Map<String, String> parameters;

        if ("stock".equals(reportType)
                || "stock-summary".equals(reportType)) {

            parameters = Map.of();

        } else {

            parameters = period.toQueryParameters();
        }

        return apiClient.download(
                "/reports/export/" + reportType,
                parameters
        );
    }

    public Set<String> getAvailableReportTypes() {

        return REPORT_TYPES;
    }

    // ==========================
    // GENERIC DATA METHODS
    // ==========================

    private <T> List<T> getList(
            String path,
            Map<String, String> parameters,
            TypeReference<List<T>> type
    ) {

        return apiClient
                .getObjectMapper()
                .convertValue(
                        apiClient.get(
                                path,
                                parameters
                        ),
                        type
                );
    }

    private <T> T getObject(
            String path,
            Map<String, String> parameters,
            Class<T> type
    ) {

        return apiClient
                .getObjectMapper()
                .convertValue(
                        apiClient.get(
                                path,
                                parameters
                        ),
                        type
                );
    }
}
