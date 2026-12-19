
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.components.MetricCard;
import com.boardspace.dialogs.CustomerDialog;
import com.boardspace.models.Customer;
import com.boardspace.services.CustomerService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class CustomersView extends VBox {

    private final CustomerService service;

    private final TableView<Customer> table =
            new TableView<>();

    private final TextField search =
            new TextField();

    private final CheckBox activeOnly =
            new CheckBox("Только активные");

    private final Label status =
            new Label();

    private final MetricCard totalMetric =
            new MetricCard(
                    "Всего клиентов",
                    "—",
                    "♙",
                    "Зарегистрированные клиенты"
            );

    private final MetricCard activeMetric =
            new MetricCard(
                    "Активные",
                    "—",
                    "✓",
                    "Действующие записи"
            );

    private final MetricCard archivedMetric =
            new MetricCard(
                    "В архиве",
                    "—",
                    "▤",
                    "Неактивные записи"
            );

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern(
                    "dd.MM.yyyy",
                    Locale.forLanguageTag("ru-RU")
            );

    private boolean busy;

    public CustomersView(ApiClient apiClient) {

        service = new CustomerService(apiClient);

        getStyleClass().add("page-container");
        setSpacing(16);

        getChildren().addAll(
                createHeading(),
                createMetrics(),
                createFilters(),
                createTable(),
                createActions(),
                status
        );

        VBox.setVgrow(table, Priority.ALWAYS);

        loadCustomers();
    }

    private HBox createHeading() {

        Label title = new Label("Клиенты");
        title.getStyleClass().add("page-title");

        Label description = new Label(
                "Управление клиентской базой магазина"
        );

        description.getStyleClass()
                .add("page-description");

        VBox heading = new VBox(
                6, title, description
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = new Button("+ Добавить клиента");

        add.getStyleClass().add("button-primary");
        add.setOnAction(event -> addCustomer());

        HBox row = new HBox(
                12, heading, spacer, add
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private HBox createMetrics() {

        HBox row = new HBox(
                12,
                totalMetric,
                activeMetric,
                archivedMetric
        );

        for (var card : row.getChildren()) {

            HBox.setHgrow(card, Priority.ALWAYS);
        }

        return row;
    }

    private VBox createFilters() {

        search.setPromptText(
                "Поиск по ФИО или телефону..."
        );

        search.setOnAction(event -> loadCustomers());

        activeOnly.setSelected(true);

        activeOnly.setOnAction(
                event -> loadCustomers()
        );

        Button find = new Button("Найти");
        find.getStyleClass().add("button-primary");

        find.setOnAction(event -> loadCustomers());

        Button reset = new Button("Сбросить");
        reset.getStyleClass().add("button-secondary");

        reset.setOnAction(event -> {

            search.clear();
            activeOnly.setSelected(true);

            loadCustomers();
        });

        HBox firstRow = new HBox(
                10, search, find, reset
        );

        firstRow.setAlignment(Pos.CENTER_LEFT);

        HBox.setHgrow(search, Priority.ALWAYS);

        VBox filters = new VBox(
                12, firstRow, activeOnly
        );

        filters.getStyleClass().add("filter-panel");

        return filters;
    }

    private TableView<Customer> createTable() {

        table.getStyleClass().add("data-table");

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        table.setPlaceholder(
                new Label("Клиенты не найдены")
        );

        table.setMinHeight(150);

        table.getColumns().add(
                column("ФИО", 220, Customer::fullName)
        );

        table.getColumns().add(
                column("Телефон", 140, Customer::phone)
        );

        table.getColumns().add(
                column("Email", 160, Customer::getEmailLabel)
        );

        table.getColumns().add(
                column(
                        "Регистрация",
                        110,
                        customer -> formatDate(
                                customer.createdAt()
                        )
                )
        );

        table.getColumns().add(
                column("Статус", 90, Customer::getStatusLabel)
        );

        table.setRowFactory(view -> {

            TableRow<Customer> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()
                        && !busy) {

                    editCustomer();
                }
            });

            return row;
        });

        return table;
    }

    private <T> TableColumn<Customer, T> column(
            String name,
            double width,
            Function<Customer, T> getter
    ) {

        TableColumn<Customer, T> column =
                new TableColumn<>(name);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        getter.apply(cell.getValue())
                )
        );

        return column;
    }

    private String formatDate(String value) {

        if (value == null || value.isBlank()) {
            return "—";
        }

        try {

            return OffsetDateTime.parse(value)
                    .format(dateFormat);

        } catch (DateTimeParseException ex) {

            return value;
        }
    }

    private FlowPane createActions() {

        Button edit = new Button("Редактировать");
        Button activate = new Button("Активировать");
        Button deactivate = new Button("В архив");

        for (Button button : List.of(
                edit, activate, deactivate
        )) {

            button.getStyleClass()
                    .add("button-secondary");
        }

        edit.setOnAction(event -> editCustomer());

        activate.setOnAction(
                event -> changeActivity(true)
        );

        deactivate.setOnAction(
                event -> changeActivity(false)
        );

        return new FlowPane(
                10, 10,
                edit, activate, deactivate
        );
    }

    private void loadCustomers() {

        if (busy) {
            return;
        }

        String query = search.getText();
        boolean onlyActive = activeOnly.isSelected();

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    List<Customer> allCustomers =
                            service.getCustomers("", false);

                    List<Customer> visibleCustomers =
                            service.getCustomers(
                                    query,
                                    onlyActive
                            );

                    return new CustomerSnapshot(
                            allCustomers,
                            visibleCustomers
                    );
                },

                snapshot -> {

                    table.setItems(
                            FXCollections.observableArrayList(
                                    snapshot.visibleCustomers()
                            )
                    );

                    updateMetrics(
                            snapshot.allCustomers()
                    );

                    setBusy(false);

                    status.setText(
                            "Найдено клиентов: "
                                    + snapshot.visibleCustomers().size()
                    );
                },

                this::showError
        );
    }

    private void updateMetrics(
            List<Customer> customers
    ) {

        long active = customers.stream()
                .filter(Customer::active)
                .count();

        long archived = customers.size() - active;

        totalMetric.setValue(
                String.valueOf(customers.size())
        );

        activeMetric.setValue(
                String.valueOf(active)
        );

        archivedMetric.setValue(
                String.valueOf(archived)
        );
    }

    private Customer selectedCustomer() {

        Customer customer = table
                .getSelectionModel()
                .getSelectedItem();

        if (customer == null) {

            AlertUtils.warning(
                    "Выбор клиента",
                    "Выберите клиента в таблице"
            );
        }

        return customer;
    }

    private void addCustomer() {

        if (busy) {
            return;
        }

        new CustomerDialog(null)
                .showAndWait()
                .ifPresent(data ->
                        executeMutation(
                                () -> service.addCustomer(data)
                        )
                );
    }

    private void editCustomer() {

        if (busy) {
            return;
        }

        Customer customer = selectedCustomer();

        if (customer == null) {
            return;
        }

        new CustomerDialog(customer)
                .showAndWait()
                .ifPresent(data ->
                        executeMutation(
                                () -> service.updateCustomer(
                                        customer.id(),
                                        data
                                )
                        )
                );
    }

    private void changeActivity(boolean activate) {

        if (busy) {
            return;
        }

        Customer customer = selectedCustomer();

        if (customer == null) {
            return;
        }

        if (customer.active() == activate) {

            AlertUtils.info(
                    "Статус клиента",
                    activate
                            ? "Клиент уже активен"
                            : "Клиент уже находится в архиве"
            );

            return;
        }

        String action = activate
                ? "Активировать"
                : "Переместить в архив";

        if (!AlertUtils.confirm(
                action,
                action + " клиента «"
                        + customer.fullName()
                        + "»?"
        )) {
            return;
        }

        executeMutation(() -> {

            if (activate) {

                service.activateCustomer(
                        customer.id()
                );

            } else {

                service.deactivateCustomer(
                        customer.id()
                );
            }
        });
    }

    private void executeMutation(
            Runnable operation
    ) {

        if (busy) {
            return;
        }

        setBusy(true);

        AsyncExecutor.execute(

                () -> {

                    operation.run();
                    return true;
                },

                result -> {

                    setBusy(false);
                    loadCustomers();
                },

                this::showError
        );
    }

    private void setBusy(boolean value) {

        busy = value;
        setDisable(value);

        status.setText(
                value ? "Загрузка данных..." : ""
        );
    }

    private void showError(Throwable error) {

        setBusy(false);

        status.setText(
                "Не удалось выполнить операцию"
        );

        AlertUtils.error(error);
    }

    private record CustomerSnapshot(
            List<Customer> allCustomers,
            List<Customer> visibleCustomers
    ) {
    }
}
