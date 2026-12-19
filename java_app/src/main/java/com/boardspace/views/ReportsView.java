
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.ReportPeriodFilter;
import com.boardspace.models.reports.ReportPeriod;
import com.boardspace.services.ReportService;

import com.boardspace.views.reports.FinanceReportView;
import com.boardspace.views.reports.ProductsReportView;
import com.boardspace.views.reports.GameZoneReportView;
import com.boardspace.views.reports.CustomersReportView;
import com.boardspace.views.reports.BookingsReportView;

import javafx.geometry.Pos;
import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;

public final class ReportsView extends ScrollPane {

    private final VBox content =
            new VBox(16);

    private final StackPane reportContent =
            new StackPane();

    private final ToggleGroup tabGroup =
            new ToggleGroup();

    private final ReportPeriodFilter periodFilter;

    private final FinanceReportView financeView;

    private final ProductsReportView productsView;

    private final GameZoneReportView gameZoneView;

    private final CustomersReportView customersView;

    private final BookingsReportView bookingsView;

    private ReportPeriod period;

    private ReportTab selectedTab =
            ReportTab.FINANCE;


    private enum ReportTab {

        FINANCE("Финансы"),

        PRODUCTS("Товары"),

        GAME_ZONE("Игровая зона"),

        CUSTOMERS("Клиенты"),

        BOOKINGS("Бронирования");

        private final String title;

        ReportTab(String title) {

            this.title = title;
        }

        public String getTitle() {

            return title;
        }
    }

    public ReportsView(
            ApiClient apiClient
    ) {

        ReportService service =
                new ReportService(apiClient);

        financeView =
                new FinanceReportView(service);

        productsView =
                new ProductsReportView(service);

        gameZoneView =
                new GameZoneReportView(service);

        customersView =
                new CustomersReportView(service);

        bookingsView =
                new BookingsReportView(service);

        periodFilter =
                new ReportPeriodFilter(
                        this::applyPeriod
                );

        period =
                periodFilter.getAppliedPeriod();

        configurePage();

        content.getChildren().addAll(

                createHeading(),

                periodFilter,

                createTabs(),

                reportContent
        );

        setContent(content);

        showTab(ReportTab.FINANCE);
    }

    private void configurePage() {

        getStyleClass().add(
                "game-zone-scroll"
        );

        setFitToWidth(true);

        setFitToHeight(false);

        setPannable(true);

        setMinWidth(0);

        setMinHeight(0);

        setMaxWidth(Double.MAX_VALUE);

        setMaxHeight(Double.MAX_VALUE);

        setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        content.getStyleClass().add(
                "page-container"
        );

        content.setAlignment(
                Pos.TOP_LEFT
        );

        content.setMinWidth(0);

        content.setMaxWidth(
                Double.MAX_VALUE
        );

        reportContent.setAlignment(
                Pos.TOP_LEFT
        );

        reportContent.setMinWidth(0);

        reportContent.setMaxWidth(
                Double.MAX_VALUE
        );
    }

    private HBox createHeading() {

        Label title = new Label(
                "Отчёты и аналитика"
        );

        title.getStyleClass().add(
                "page-title"
        );

        Label description = new Label(
                "Анализ деятельности магазина "
                + "и игровой зоны BoardSpace"
        );

        description.getStyleClass().add(
                "page-description"
        );

        description.setWrapText(true);

        VBox text = new VBox(
                5,
                title,
                description
        );

        text.setMinWidth(0);

        Region spacer = new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        Button refreshButton =
                new Button("Обновить");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> refresh()
        );

        HBox heading = new HBox(
                12,
                text,
                spacer,
                refreshButton
        );

        heading.setAlignment(
                Pos.CENTER_LEFT
        );

        return heading;
    }
    private FlowPane createTabs() {

        FlowPane tabs = new FlowPane();

        tabs.setHgap(8);

        tabs.setVgap(8);

        tabs.getStyleClass().add(
                "report-tabs"
        );

        for (ReportTab tab : ReportTab.values()) {

            ToggleButton button =
                    new ToggleButton(
                            tab.getTitle()
                    );

            button.getStyleClass().add(
                    "report-tab"
            );

            button.setToggleGroup(
                    tabGroup
            );

            button.setUserData(tab);

            button.setSelected(
                    tab == selectedTab
            );

            button.setOnAction(event -> {

                if (!button.isSelected()) {

                    button.setSelected(true);
                }

                showTab(tab);
            });

            tabs.getChildren().add(button);
        }

        return tabs;
    }

    private void showTab(
            ReportTab tab
    ) {

        selectedTab = tab;

        Node view = switch (tab) {

            case FINANCE ->
                    financeView;

            case PRODUCTS ->
                    productsView;

            case GAME_ZONE ->
                    gameZoneView;

            case CUSTOMERS ->
                    customersView;

            case BOOKINGS ->
                    bookingsView;
        };

        reportContent.getChildren().setAll(
                view
        );

        loadSelectedReport();
    }

    private void applyPeriod(
            ReportPeriod requestedPeriod
    ) {

        period = requestedPeriod;

        loadSelectedReport();
    }

    private void loadSelectedReport() {

        switch (selectedTab) {

            case FINANCE ->
                    financeView.loadData(period);

            case PRODUCTS ->
                    productsView.loadData(period);

            case GAME_ZONE ->
                    gameZoneView.loadData(period);

            case CUSTOMERS ->
                    customersView.loadData(period);

            case BOOKINGS ->
                    bookingsView.loadData(period);
        }
    }

    public void refresh() {

        loadSelectedReport();
    }
}
