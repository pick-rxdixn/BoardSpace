package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.Header;
import com.boardspace.components.Sidebar;
import com.boardspace.controllers.NavigationController;
import com.boardspace.views.BookingsView;
import com.boardspace.views.SessionsView;
import com.boardspace.views.CheckoutView;
import com.boardspace.views.PlayLibraryView;
import com.boardspace.models.Page;
import com.boardspace.services.SystemService;

import javafx.concurrent.Task;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public final class MainView extends BorderPane {

    private final SystemService systemService;

    private final Sidebar sidebar;
    private final Header header;

    private final NavigationController navigation;

    private boolean checkingConnection;

    public MainView(ApiClient apiClient) {

        this.systemService =
                new SystemService(apiClient);

        getStyleClass().add("main-layout");

        StackPane contentArea = new StackPane();

        contentArea.getStyleClass().add(
                "workspace"
        );

        navigation =
                new NavigationController(
                        contentArea
                );
                
        navigation.register(
                Page.DASHBOARD,
                () -> new DashboardView(apiClient)
        );

        navigation.register(
                Page.CATALOG,
                () -> new CatalogView(apiClient)
        );

        navigation.register(
                Page.CUSTOMERS,
                () -> new CustomersView(apiClient)
        );

        navigation.register(
                Page.GAME_ZONE,
                () -> new GameZoneView(apiClient)
        );
        
        navigation.register(
                Page.BOOKINGS,
                () -> new BookingsView(apiClient)
        );

        navigation.register(
                Page.SESSIONS,
                () -> new SessionsView(apiClient)
        );

        navigation.register(
                Page.PLAY_LIBRARY,
                () -> new PlayLibraryView(apiClient)
        );

        navigation.register(
                Page.CHECKOUT,
                () -> new CheckoutView(apiClient)
        );

        navigation.register(
                Page.SALES,
                () -> new SalesView(apiClient)
        );

        navigation.register(
                Page.REPORTS,
                () -> new ReportsView(apiClient)
        );

        navigation.register(
                Page.SETTINGS,
                () -> new SettingsView(apiClient)
        );

        sidebar = new Sidebar(
                this::navigate
        );

        header = new Header(
                this::refresh
        );

        BorderPane workspace =
                new BorderPane();

        workspace.setTop(header);
        workspace.setCenter(contentArea);

        setLeft(sidebar);
        setCenter(workspace);

        navigate(Page.DASHBOARD);

        checkConnection();
    }

    private void navigate(Page page) {

        navigation.navigate(page);

        sidebar.setActivePage(page);

        header.setPage(page);
    }

    private void refresh() {

        navigation.refresh();

        checkConnection();
    }

    private void checkConnection() {

        if (checkingConnection) {
            return;
        }

        checkingConnection = true;

        sidebar.setConnectionPending();

        header.setRefreshing(true);

        Task<Boolean> task = new Task<>() {

            @Override
            protected Boolean call() {

                return systemService
                        .checkConnection();
            }
        };

        task.setOnSucceeded(event -> {

            sidebar.setConnectionOnline(
                    Boolean.TRUE.equals(
                            task.getValue()
                    )
            );

            finishConnectionCheck();
        });

        task.setOnFailed(event -> {

            sidebar.setConnectionOnline(
                    false
            );

            finishConnectionCheck();
        });

        Thread thread = new Thread(
                task,
                "boardspace-status-check"
        );

        thread.setDaemon(true);
        thread.start();
    }

    private void finishConnectionCheck() {

        checkingConnection = false;

        header.setRefreshing(false);
    }
}
