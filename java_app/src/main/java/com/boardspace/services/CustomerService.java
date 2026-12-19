
package com.boardspace.services;

import com.boardspace.api.ApiClient;
import com.boardspace.models.Customer;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CustomerService {

    private final ApiClient apiClient;

    public CustomerService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public List<Customer> getCustomers(
            String search,
            boolean activeOnly
    ) {

        Map<String, String> params = new HashMap<>();

        if (search != null && !search.isBlank()) {
            params.put("search", search.trim());
        }

        params.put(
                "active_only",
                String.valueOf(activeOnly)
        );

        return apiClient.getObjectMapper().convertValue(
                apiClient.get("/customers", params),
                new TypeReference<List<Customer>>() {}
        );
    }

    public Customer getCustomer(int customerId) {

        return apiClient.getObjectMapper().convertValue(
                apiClient.get("/customers/" + customerId),
                Customer.class
        );
    }

    public void addCustomer(Map<String, Object> data) {

        apiClient.post("/customers", data);
    }

    public void updateCustomer(
            int customerId,
            Map<String, Object> data
    ) {

        apiClient.put(
                "/customers/" + customerId,
                data
        );
    }

    public void activateCustomer(int customerId) {

        apiClient.patch(
                "/customers/" + customerId + "/activate",
                Map.of()
        );
    }

    public void deactivateCustomer(int customerId) {

        apiClient.patch(
                "/customers/" + customerId + "/deactivate",
                Map.of()
        );
    }
}
