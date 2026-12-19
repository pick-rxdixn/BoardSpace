
package com.boardspace.models;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Customer(

        int id,

        @JsonProperty("full_name")
        String fullName,

        String phone,

        String email,

        @JsonProperty("is_active")
        boolean active,

        @JsonProperty("created_at")
        String createdAt

) {

    public String getStatusLabel() {
        return active ? "Активен" : "В архиве";
    }

    public String getEmailLabel() {

        return email == null || email.isBlank()
                ? "—"
                : email;
    }

    @Override
    public String toString() {
        return fullName;
    }
}
