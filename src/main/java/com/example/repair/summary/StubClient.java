package com.example.repair.summary;

import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class StubClient {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public StubClient(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    public PartsInfo fetchParts(String baseUrl, String deviceName) {
        return fetch(baseUrl, deviceName, PartsInfo.class);
    }

    public DeliveryInfo fetchDelivery(String baseUrl, String deviceName) {
        return fetch(baseUrl, deviceName, DeliveryInfo.class);
    }

    private <T> T fetch(String baseUrl, String deviceName, Class<T> type) {
        URI uri = URI.create(buildUrl(baseUrl, deviceName));
        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Accept", "application/json")
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("HTTP " + response.statusCode());
            }
            return objectMapper.readValue(response.body(), type);
        } catch (IOException exception) {
            throw new IllegalStateException(exception.getMessage(), exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Request was interrupted", exception);
        }
    }

    private String buildUrl(String baseUrl, String deviceName) {
        String separator = baseUrl.contains("?") ? "&" : "?";
        return baseUrl + separator + "deviceName=" + URLEncoder.encode(deviceName, StandardCharsets.UTF_8);
    }
}
