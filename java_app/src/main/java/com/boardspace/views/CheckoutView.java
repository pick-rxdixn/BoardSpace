
package com.boardspace.views;

import com.boardspace.api.ApiClient;
import com.boardspace.dialogs.CheckoutDialog;
import com.boardspace.models.*;
import com.boardspace.services.CatalogService;
import com.boardspace.services.CustomerService;
import com.boardspace.services.SaleService;
import com.boardspace.utils.AlertUtils;
import com.boardspace.utils.AsyncExecutor;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

public final class CheckoutView extends ScrollPane {

    private final SaleService service;
    private final CatalogService catalogService;
    private final CustomerService customerService;

    private final Cart cart = new Cart();

    private final VBox content = new VBox(16);

    private final TableView<SellableProduct> productsTable =
            new TableView<>();

    private final TableView<CartItem> cartTable =
            new TableView<>();

    private final TextField searchField =
            new TextField();

    private final ComboBox<Category> categoryFilter =
            new ComboBox<>();

    private final Label statusLabel =
            new Label();

    private final Label itemsCountLabel =
            new Label("Позиций: 0");

    private final Label quantityLabel =
            new Label("Товаров: 0");

    private final Label totalLabel =
            new Label("0,00 ₽");

    private final Button addButton =
            new Button("+ В корзину");

    private final Button increaseButton =
            new Button("+");

    private final Button decreaseButton =
            new Button("−");

    private final Button removeButton =
            new Button("Удалить");

    private final Button clearButton =
            new Button("Очистить");

    private final Button checkoutButton =
            new Button("Оформить продажу");

    private boolean busy;

    private boolean checkoutUncertain;

    private static final NumberFormat MONEY_FORMAT =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("ru-RU")
            );

    public CheckoutView(ApiClient apiClient) {

        service = new SaleService(apiClient);

        catalogService =
                new CatalogService(apiClient);

        customerService =
                new CustomerService(apiClient);

        configurePage();

        content.getChildren().addAll(
                createHeading(),
                createWorkspace(),
                statusLabel
        );

        setContent(content);

        refreshCart();

        initializeData();
    }

    private void configurePage() {

        getStyleClass().add("game-zone-scroll");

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

        content.setAlignment(Pos.TOP_LEFT);

        content.setMaxWidth(Double.MAX_VALUE);
    }

    private HBox createHeading() {

        Label title = new Label(
                "Оформление продажи"
        );

        title.getStyleClass().add("page-title");

        Label description = new Label(
                "Рабочее место кассира BoardSpace"
        );

        description.getStyleClass().add(
                "page-description"
        );

        VBox heading = new VBox(
                6,
                title,
                description
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshButton =
                new Button("Обновить товары");

        refreshButton.getStyleClass().add(
                "button-secondary"
        );

        refreshButton.setOnAction(
                event -> loadProducts()
        );

        HBox row = new HBox(
                12,
                heading,
                spacer,
                refreshButton
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    private GridPane createWorkspace() {

        GridPane grid = new GridPane();

        grid.setHgap(16);
        grid.setVgap(16);

        ColumnConstraints left =
                new ColumnConstraints();

        left.setPercentWidth(50);
        left.setHgrow(Priority.ALWAYS);
        left.setFillWidth(true);

        ColumnConstraints right =
                new ColumnConstraints();

        right.setPercentWidth(50);
        right.setHgrow(Priority.ALWAYS);
        right.setFillWidth(true);

        grid.getColumnConstraints().addAll(
                left,
                right
        );

        VBox productsPanel =
                createProductsPanel();

        VBox cartPanel =
                createCartPanel();

        grid.add(productsPanel, 0, 0);
        grid.add(cartPanel, 1, 0);

        GridPane.setValignment(
                productsPanel,
                javafx.geometry.VPos.TOP
        );

        GridPane.setValignment(
                cartPanel,
                javafx.geometry.VPos.TOP
        );

        return grid;
    }

    private VBox createProductsPanel() {

        Label title = new Label(
                "Каталог товаров"
        );

        title.getStyleClass().add(
                "checkout-panel-title"
        );

        Label description = new Label(
                "Выберите игру для добавления в корзину"
        );

        description.getStyleClass().add(
                "page-description"
        );

        description.setWrapText(true);

        addButton.getStyleClass().add(
                "button-primary"
        );

        addButton.setMaxWidth(Double.MAX_VALUE);

        addButton.setOnAction(
                event -> addSelectedProduct()
        );

        VBox panel = new VBox(
                12,
                title,
                description,
                createProductFilters(),
                createProductsTable(),
                addButton
        );

        panel.getStyleClass().add(
                "checkout-panel"
        );

        panel.setMinWidth(0);
        panel.setMaxWidth(Double.MAX_VALUE);

        return panel;
    }

    private VBox createProductFilters() {

        searchField.setPromptText(
                "Поиск настольной игры..."
        );

        searchField.setMaxWidth(Double.MAX_VALUE);

        searchField.setOnAction(
                event -> loadProducts()
        );

        categoryFilter.setPromptText(
                "Все категории"
        );

        categoryFilter.setMaxWidth(
                Double.MAX_VALUE
        );

        Button searchButton =
                new Button("Найти");

        searchButton.getStyleClass().add(
                "button-primary"
        );

        searchButton.setOnAction(
                event -> loadProducts()
        );

        Button resetButton =
                new Button("Сбросить");

        resetButton.getStyleClass().add(
                "button-secondary"
        );

        resetButton.setOnAction(
                event -> {

                    searchField.clear();

                    categoryFilter.setValue(null);

                    loadProducts();
                }
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.getChildren().addAll(
                searchButton,
                resetButton
        );

        return new VBox(
                8,
                searchField,
                categoryFilter,
                actions
        );
    }

    private TableView<SellableProduct>
            createProductsTable() {

        productsTable.getStyleClass().add(
                "data-table"
        );

        productsTable.setPrefHeight(360);

        productsTable.setMinWidth(0);

        productsTable.setPlaceholder(
                new Label("Товары не найдены")
        );

        productsTable.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        productsTable.getColumns().add(
                createColumn(
                        "Название",
                        SellableProduct::title,
                        150
                )
        );

        productsTable.getColumns().add(
                createColumn(
                        "Цена",
                        product -> formatMoney(
                                product.price()
                        ),
                        100
                )
        );

        productsTable.getColumns().add(
                createColumn(
                        "Остаток",
                        product -> String.valueOf(
                                product.stock()
                        ),
                        65
                )
        );

        productsTable.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateButtons()
                );

        productsTable.setRowFactory(
                view -> {

                    TableRow<SellableProduct> row =
                            new TableRow<>();

                    row.setOnMouseClicked(
                            event -> {

                                if (event.getClickCount() == 2
                                        && !row.isEmpty()
                                        && !busy
                                        && !checkoutUncertain) {

                                    addProduct(
                                            row.getItem()
                                    );
                                }
                            }
                    );

                    return row;
                }
        );

        return productsTable;
    }

    private VBox createCartPanel() {

        Label title = new Label("Корзина");

        title.getStyleClass().add(
                "checkout-panel-title"
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        clearButton.getStyleClass().add(
                "button-secondary"
        );

        clearButton.setOnAction(
                event -> clearCart()
        );

        HBox heading = new HBox(
                10,
                title,
                spacer,
                clearButton
        );

        heading.setAlignment(Pos.CENTER_LEFT);

        checkoutButton.getStyleClass().add(
                "button-primary"
        );

        checkoutButton.setMaxWidth(
                Double.MAX_VALUE
        );

        checkoutButton.setPrefHeight(44);

        checkoutButton.setOnAction(
                event -> prepareCheckout()
        );

        VBox panel = new VBox(
                12,
                heading,
                createCartTable(),
                createCartActions(),
                new Separator(),
                createTotalPanel(),
                checkoutButton
        );

        panel.getStyleClass().add(
                "checkout-panel"
        );

        panel.setMinWidth(0);
        panel.setMaxWidth(Double.MAX_VALUE);

        return panel;
    }

    private TableView<CartItem> createCartTable() {

        cartTable.getStyleClass().add(
                "data-table"
        );

        cartTable.setPrefHeight(310);

        cartTable.setMinWidth(0);

        cartTable.setPlaceholder(
                new Label("Корзина пуста")
        );

        cartTable.setColumnResizePolicy(
                TableView
                    .CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        cartTable.getColumns().add(
                createColumn(
                        "Товар",
                        CartItem::getTitle,
                        130
                )
        );

        cartTable.getColumns().add(
                createColumn(
                        "Кол-во",
                        item -> String.valueOf(
                                item.getQuantity()
                        ),
                        60
                )
        );

        cartTable.getColumns().add(
                createColumn(
                        "Цена",
                        item -> formatMoney(
                                item.getUnitPrice()
                        ),
                        90
                )
        );

        cartTable.getColumns().add(
                createColumn(
                        "Сумма",
                        item -> formatMoney(
                                item.getSubtotal()
                        ),
                        100
                )
        );

        cartTable.getSelectionModel()
                .selectedItemProperty()
                .addListener(
                        (obs, oldValue, newValue) ->
                                updateButtons()
                );

        return cartTable;
    }

    private FlowPane createCartActions() {

        increaseButton.getStyleClass().add(
                "button-secondary"
        );

        decreaseButton.getStyleClass().add(
                "button-secondary"
        );

        removeButton.getStyleClass().add(
                "button-secondary"
        );

        increaseButton.setPrefWidth(44);
        decreaseButton.setPrefWidth(44);

        increaseButton.setOnAction(
                event -> changeQuantity(1)
        );

        decreaseButton.setOnAction(
                event -> changeQuantity(-1)
        );

        removeButton.setOnAction(
                event -> removeSelectedItem()
        );

        FlowPane actions = new FlowPane();

        actions.setHgap(8);
        actions.setVgap(8);

        actions.setAlignment(Pos.CENTER_LEFT);

        actions.getChildren().addAll(
                decreaseButton,
                increaseButton,
                removeButton
        );

        return actions;
    }

    private VBox createTotalPanel() {

        itemsCountLabel.getStyleClass().add(
                "checkout-summary-caption"
        );

        quantityLabel.getStyleClass().add(
                "checkout-summary-caption"
        );

        Label title = new Label(
                "Итого к оплате"
        );

        title.getStyleClass().add(
                "checkout-summary-title"
        );

        totalLabel.getStyleClass().add(
                "checkout-total"
        );

        HBox counters = new HBox(
                16,
                itemsCountLabel,
                quantityLabel
        );

        counters.setAlignment(Pos.CENTER_LEFT);

        VBox panel = new VBox(
                8,
                counters,
                title,
                totalLabel
        );

        panel.getStyleClass().add(
                "checkout-summary"
        );

        return panel;
    }

    private <T> TableColumn<T, String> createColumn(
            String title,
            Function<T, String> extractor,
            double width
    ) {

        TableColumn<T, String> column =
                new TableColumn<>(title);

        column.setPrefWidth(width);

        column.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        extractor.apply(
                                cell.getValue()
                        )
                )
        );

        return column;
    }

    private void initializeData() {

        setBusy(true);

        AsyncExecutor.execute(

                catalogService::getCategories,

                categories -> {

                    categoryFilter.getItems()
                            .setAll(categories);

                    setBusy(false);

                    loadProducts();
                },

                this::showError
        );
    }

    private void loadProducts() {

        if (busy) {
            return;
        }

        String search = searchField.getText();

        Category category =
                categoryFilter.getValue();

        Integer categoryId =
                category == null
                        ? null
                        : category.id();

        setBusy(true);

        AsyncExecutor.execute(

                () -> service.getProducts(
                        search,
                        categoryId
                ),

                products -> {

                    productsTable.getItems()
                            .setAll(products);

                    setBusy(false);

                    if (checkoutUncertain) {

                        statusLabel.setText(
                                "Проверьте историю продаж: "
                                + "результат оформления неизвестен."
                        );

                    } else {

                        statusLabel.setText(
                                "Найдено товаров: "
                                + products.size()
                        );
                    }
                },

                this::showError
        );
    }

    private void addSelectedProduct() {

        SellableProduct product =
                productsTable.getSelectionModel()
                        .getSelectedItem();

        if (product != null) {

            addProduct(product);
        }
    }

    private void addProduct(
            SellableProduct product
    ) {

        if (busy || checkoutUncertain) {
            return;
        }

        try {

            cart.addGame(product);

            refreshCart();

            selectCartItem(product.id());

            statusLabel.setText(
                    "Добавлено: " + product.title()
            );

        } catch (IllegalArgumentException error) {

            AlertUtils.warning(
                    "Корзина",
                    error.getMessage()
            );
        }
    }

    private void changeQuantity(int direction) {

        if (busy || checkoutUncertain) {
            return;
        }

        CartItem item =
                cartTable.getSelectionModel()
                        .getSelectedItem();

        if (item == null) {
            return;
        }

        int gameId = item.getGameId();

        try {

            if (direction > 0) {

                cart.increaseQuantity(gameId);

            } else {

                cart.decreaseQuantity(gameId);
            }

            refreshCart();

            selectCartItem(gameId);

        } catch (IllegalArgumentException error) {

            AlertUtils.warning(
                    "Корзина",
                    error.getMessage()
            );
        }
    }

    private void removeSelectedItem() {

        if (busy || checkoutUncertain) {
            return;
        }

        CartItem item =
                cartTable.getSelectionModel()
                        .getSelectedItem();

        if (item == null) {
            return;
        }

        cart.removeGame(item.getGameId());

        refreshCart();

        statusLabel.setText(
                "Товар удалён из корзины."
        );
    }

    private void clearCart() {

        if (busy || cart.isEmpty()) {
            return;
        }

        String message = checkoutUncertain
                ? "Результат предыдущего оформления неизвестен.\n"
                    + "Проверьте историю продаж перед очисткой.\n\n"
                    + "Очистить корзину и начать новую покупку?"
                : "Удалить все товары из корзины?";

        boolean confirmed = AlertUtils.confirm(
                "Очистка корзины",
                message
        );

        if (!confirmed) {
            return;
        }

        cart.clear();

        checkoutUncertain = false;

        refreshCart();

        statusLabel.setText(
                "Корзина очищена."
        );

        loadProducts();
    }

    private void refreshCart() {

        cartTable.getItems().setAll(
                cart.getItems()
        );

        cartTable.refresh();

        itemsCountLabel.setText(
                "Позиций: " + cart.getItemsCount()
        );

        quantityLabel.setText(
                "Товаров: " + cart.getTotalQuantity()
        );

        totalLabel.setText(
                formatMoney(cart.getTotalAmount())
        );

        updateButtons();
    }

    private void selectCartItem(int gameId) {

        for (CartItem item : cartTable.getItems()) {

            if (item.getGameId() == gameId) {

                cartTable.getSelectionModel()
                        .select(item);

                break;
            }
        }
    }

    private void updateButtons() {

        SellableProduct product =
                productsTable.getSelectionModel()
                        .getSelectedItem();

        CartItem item =
                cartTable.getSelectionModel()
                        .getSelectedItem();

        int quantityInCart = 0;

        if (product != null) {

            CartItem existing =
                    cart.getItem(product.id());

            if (existing != null) {

                quantityInCart =
                        existing.getQuantity();
            }
        }

        boolean locked =
                busy || checkoutUncertain;

        addButton.setDisable(
                locked
                || product == null
                || quantityInCart >= product.stock()
        );

        increaseButton.setDisable(
                locked
                || item == null
                || item.getQuantity()
                        >= item.getAvailableStock()
        );

        decreaseButton.setDisable(
                locked || item == null
        );

        removeButton.setDisable(
                locked || item == null
        );

        clearButton.setDisable(
                busy || cart.isEmpty()
        );

        checkoutButton.setDisable(
                locked || cart.isEmpty()
        );
    }

    private void prepareCheckout() {

        if (busy
                || cart.isEmpty()
                || checkoutUncertain) {

            return;
        }

        setBusy(true);

        statusLabel.setText(
                "Проверка корзины на сервере..."
        );

        AsyncExecutor.execute(

                () -> new CheckoutSnapshot(

                        service.previewCart(cart),

                        customerService.getCustomers(
                                "",
                                true
                        )
                ),

                result -> {

                    setBusy(false);

                    CheckoutDialog dialog =
                            new CheckoutDialog(
                                    result.preview(),
                                    result.customers()
                            );

                    dialog.showAndWait()
                            .ifPresent(
                                    this::completeCheckout
                            );
                },

                this::showError
        );
    }

    private void completeCheckout(
            CheckoutDialog.CheckoutRequest request
    ) {

        if (busy
                || cart.isEmpty()
                || checkoutUncertain) {

            return;
        }

        setBusy(true);

        statusLabel.setText(
                "Оформление продажи..."
        );

        AsyncExecutor.execute(

                () -> service.checkout(
                        cart,
                        request.paymentMethod(),
                        request.customerId(),
                        request.notes()
                ),

                result -> {

                    BigDecimal localTotal =
                            cart.getTotalAmount();

                    cart.clear();

                    checkoutUncertain = false;

                    setBusy(false);

                    refreshCart();

                    statusLabel.setText(
                            "Продажа успешно оформлена."
                    );

                    String message =
                            "Продажа успешно оформлена.";

                    if (result != null
                            && result.hasNonNull("sale_id")) {

                        message += "\nНомер продажи: "
                                + result.path("sale_id")
                                        .asText();
                    }

                    if (result != null
                            && result.hasNonNull("total_amount")) {

                        message += "\nСумма: "
                                + result.path("total_amount")
                                        .asText()
                                + " ₽";

                    } else {

                        message += "\nСумма корзины: "
                                + formatMoney(localTotal);
                    }

                    AlertUtils.info(
                            "Продажа завершена",
                            message
                    );

                    loadProducts();
                },

                this::handleCheckoutError
        );
    }

    private void handleCheckoutError(
            Throwable error
    ) {

        checkoutUncertain = true;

        setBusy(false);

        statusLabel.setText(
                "Не удалось подтвердить результат продажи."
        );

        AlertUtils.error(

                "Ошибка оформления продажи",

                "Корзина сохранена.\n\n"
                + error.getMessage()
                + "\n\nПеред повторным оформлением "
                + "проверьте историю продаж. "
                + "Это позволит избежать дублирования покупки."
        );
    }

    private void setBusy(boolean value) {

        busy = value;

        content.setDisable(value);

        statusLabel.setText(
                value
                        ? "Загрузка данных..."
                        : ""
        );

        updateButtons();
    }

    private void showError(Throwable error) {

        setBusy(false);

        statusLabel.setText(
                "Не удалось выполнить операцию."
        );

        AlertUtils.error(error);
    }

    private static String formatMoney(
            BigDecimal amount
    ) {

        return MONEY_FORMAT.format(amount);
    }

    private record CheckoutSnapshot(

            CartPreview preview,

            List<Customer> customers

    ) {
    }
}
