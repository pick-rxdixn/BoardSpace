package com.boardspace.api;

import com.boardspace.config.AppConfig;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.StringJoiner;

public final class ApiClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String baseUrl;

    public ApiClient() {

        this.baseUrl = AppConfig.API_BASE_URL;

        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(
                        Duration.ofSeconds(
                                AppConfig.CONNECT_TIMEOUT
                        )
                )
                .build();

        this.objectMapper = new ObjectMapper();

        objectMapper.registerModule(
                new JavaTimeModule()
        );

        objectMapper.disable(
                DeserializationFeature
                        .FAIL_ON_UNKNOWN_PROPERTIES
        );

        objectMapper.disable(
                SerializationFeature
                        .WRITE_DATES_AS_TIMESTAMPS
        );
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public JsonNode get(String path) {
        return request("GET", path, null);
    }

    public JsonNode get(
            String path,
            Map<String, ?> parameters
    ) {
        return get(
                buildPath(path, parameters)
        );
    }

    public JsonNode post(
            String path,
            Object body
    ) {
        return request("POST", path, body);
    }

    public JsonNode put(
            String path,
            Object body
    ) {
        return request("PUT", path, body);
    }

    public JsonNode patch(
            String path,
            Object body
    ) {
        return request("PATCH", path, body);
    }

    public JsonNode delete(String path) {
        return request("DELETE", path, null);
    }

    private HttpRequest.Builder requestBuilder(
            String path
    ) {
        String normalizedPath = path.startsWith("/")
                ? path
                : "/" + path;

        return HttpRequest.newBuilder()
                .uri(
                        URI.create(
                                baseUrl + normalizedPath
                        )
                )
                .timeout(
                        Duration.ofSeconds(
                                AppConfig.REQUEST_TIMEOUT
                        )
                );
    }

    private JsonNode request(
            String method,
            String path,
            Object body
    ) {

        try {

            HttpRequest.BodyPublisher publisher =
                    body == null
                            ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(
                                    objectMapper.writeValueAsString(body),
                                    StandardCharsets.UTF_8
                            );

            HttpRequest request = requestBuilder(path)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .method(method, publisher)
                    .build();

            HttpResponse<String> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofString(
                                    StandardCharsets.UTF_8
                            )
                    );

            int statusCode = response.statusCode();

            if (statusCode < 200 || statusCode >= 300) {

                throw new ApiException(
                        statusCode,
                        "HTTP " + statusCode
                                + " | " + method
                                + " " + path
                                + " | "
                                + extractErrorMessage(response.body())
                );
            }

            JsonNode result =
                    objectMapper.readTree(response.body());

            if (result == null || !result.isObject()) {
                throw new ApiException(
                        statusCode,
                        "Некорректный ответ сервера"
                );
            }

            if (!result.path("success").asBoolean(false)) {

                throw new ApiException(
                        statusCode,
                        extractErrorMessage(response.body())
                );
            }

            if (!result.has("data")) {
                throw new ApiException(
                        statusCode,
                        "В ответе сервера отсутствуют данные"
                );
            }

            return result.get("data");

        } catch (IOException exception) {

            throw new ApiException(
                    0,
                    "Ошибка обмена данными с сервером",
                    exception
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ApiException(
                    0,
                    "Запрос был прерван",
                    exception
            );
        }
    }

    public byte[] download(
            String path,
            Map<String, ?> parameters
    ) {

        try {

            HttpRequest request = requestBuilder(
                    buildPath(path, parameters)
            )
                    .header("Accept", "text/csv")
                    .GET()
                    .build();

            HttpResponse<byte[]> response =
                    httpClient.send(
                            request,
                            HttpResponse.BodyHandlers.ofByteArray()
                    );

            int statusCode = response.statusCode();

            if (statusCode < 200 || statusCode >= 300) {

                throw new ApiException(
                        statusCode,
                        extractErrorMessage(
                                new String(
                                        response.body(),
                                        StandardCharsets.UTF_8
                                )
                        )
                );
            }

            return response.body();

        } catch (IOException exception) {

            throw new ApiException(
                    0,
                    "Не удалось скачать файл",
                    exception
            );

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new ApiException(
                    0,
                    "Загрузка файла прервана",
                    exception
            );
        }
    }

    private String extractErrorMessage(String body) {

        if (body == null || body.isBlank()) {
            return "Пустой ответ сервера";
        }

        try {

            JsonNode result = objectMapper.readTree(body);

            if (result == null) {
                return body;
            }

            JsonNode error = result.path("error");

            if (error.isTextual()) {
                return error.asText();
            }

            if (error.path("message").isTextual()) {
                return error.path("message").asText();
            }

            JsonNode message = result.path("message");

            if (message.isTextual()) {
                return message.asText();
            }

            JsonNode detail = result.path("detail");

            if (detail.isTextual()) {
                return detail.asText();
            }

            if (detail.isArray() && !detail.isEmpty()) {

                StringJoiner errors = new StringJoiner("; ");

                for (JsonNode item : detail) {
                    errors.add(
                            item.path("msg").asText(item.toString())
                    );
                }

                return errors.toString();
            }

            if (detail.isObject()) {
                return detail.toString();
            }

        } catch (IOException ignored) {
        }

        return body;
    }


    private String buildPath(
            String path,
            Map<String, ?> parameters
    ) {

        if (parameters == null || parameters.isEmpty()) {
            return path;
        }

        StringJoiner query = new StringJoiner("&");

        parameters.forEach((key, value) -> {

            if (value != null
                    && !value.toString().isBlank()) {

                query.add(
                        encode(key)
                                + "="
                                + encode(value.toString())
                );
            }
        });

        if (query.length() == 0) {
            return path;
        }

        return path
                + (path.contains("?") ? "&" : "?")
                + query;
    }

    private String encode(String value) {

        return URLEncoder.encode(
                value,
                StandardCharsets.UTF_8
        );
    }
}