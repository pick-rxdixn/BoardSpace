
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.*;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;

import java.time.OffsetDateTime;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class SaleService {

    private static final String BASE_PATH =
            "/sales";

    private final ApiClient apiClient;

    public SaleService(ApiClient apiClient) {

        this.apiClient = apiClient;
    }

    public List<Sale> getSales() {

        return getSales(
                "",
                null,
                null,
                null,
                null
        );
    }

    public List<Sale> getSales(
            String search,
            PaymentMethod paymentMethod,
            OffsetDateTime startAt,
            OffsetDateTime endAt,
            Integer customerId
    ) {

        Map<String, String> params =
                new HashMap<>();

        if (search != null && !search.isBlank()) {

            params.put(
                    "search",
                    search.trim()
            );
        }

        if (paymentMethod != null) {

            params.put(
                    "payment_method",
                    paymentMethod.getCode()
            );
        }

        if (startAt != null) {

            params.put(
                    "start_at",
                    startAt.toString()
            );
        }

        if (endAt != null) {

            params.put(
                    "end_at",
                    endAt.toString()
            );
        }

        if (customerId != null) {

            params.put(
                    "customer_id",
                    customerId.toString()
            );
        }

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH,
                                params
                        ),
                        new TypeReference<List<Sale>>() {}
                );
    }

    public Sale getSale(int saleId) {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/" + saleId
                        ),
                        Sale.class
                );
    }

    public SaleStatistics getStatistics() {

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/statistics"
                        ),
                        SaleStatistics.class
                );
    }

    public List<SellableProduct> getProducts(
            String search,
            Integer categoryId
    ) {

        Map<String, String> params =
                new HashMap<>();

        if (search != null && !search.isBlank()) {

            params.put(
                    "search",
                    search.trim()
            );
        }

        if (categoryId != null) {

            params.put(
                    "category_id",
                    categoryId.toString()
            );
        }

        return apiClient.getObjectMapper()
                .convertValue(
                        apiClient.get(
                                BASE_PATH + "/products",
                                params
                        ),
                        new TypeReference<
                                List<SellableProduct>
                        >() {}
                );
    }

    public CartPreview previewCart(Cart cart) {

        validateCart(cart);

        JsonNode response = apiClient.post(

                BASE_PATH + "/preview",

                Map.of(
                        "items",
                        cart.toRequestItems()
                )
        );

        return apiClient.getObjectMapper()
                .convertValue(
                        response,
                        CartPreview.class
                );
    }

    public JsonNode checkout(
            Cart cart,
            PaymentMethod paymentMethod,
            Integer customerId,
            String notes
    ) {

        validateCart(cart);

        Objects.requireNonNull(
                paymentMethod,
                "Необходимо выбрать способ оплаты."
        );

        if (customerId != null && customerId <= 0) {

            throw new IllegalArgumentException(
                    "Некорректный идентификатор клиента."
            );
        }

        Map<String, Object> data =
                new HashMap<>();

        data.put(
                "items",
                cart.toRequestItems()
        );

        data.put(
                "payment_method",
                paymentMethod.getCode()
        );

        data.put(
                "customer_id",
                customerId
        );

        data.put(
                "notes",
                notes == null || notes.isBlank()
                        ? null
                        : notes.trim()
        );

        return apiClient.post(
                BASE_PATH + "/checkout",
                data
        );
    }

    public List<SaleItem> getSaleItems(
            int saleId
    ) {

        return apiClient.getObjectMapper()
                .convertValue(

                        apiClient.get(
                                BASE_PATH
                                + "/"
                                + saleId
                                + "/items"
                        ),

                        new TypeReference<List<SaleItem>>() {}
                );
    }

    public SaleDetails getSaleDetails(
            int saleId
    ) {

        Sale sale = getSale(saleId);

        List<SaleItem> items =
                getSaleItems(saleId);

        return new SaleDetails(
                sale,
                items
        );
    }

    public SaleReceipt getReceipt(
            int saleId
    ) {

        return apiClient.getObjectMapper()
                .convertValue(

                        apiClient.get(
                                BASE_PATH
                                + "/"
                                + saleId
                                + "/receipt"
                        ),

                        SaleReceipt.class
                );
    }

    public JsonNode getPaymentStatistics() {

        return apiClient.get(
                BASE_PATH + "/payment-statistics"
        );
    }

    public JsonNode getTopGames(int limit) {

        if (limit < 1 || limit > 100) {

            throw new IllegalArgumentException(
                    "Лимит должен быть от 1 до 100."
            );
        }

        return apiClient.get(
                BASE_PATH + "/top-games",
                Map.of(
                        "limit",
                        String.valueOf(limit)
                )
        );
    }

    private void validateCart(Cart cart) {

        if (cart == null || cart.isEmpty()) {

            throw new IllegalArgumentException(
                    "Корзина пуста."
            );
        }
    }
}
