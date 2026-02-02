package com.urlshort.urlshort.presentation;

import com.urlshort.urlshort.presentation.dto.CreateShortUrlRequest;
import com.urlshort.urlshort.presentation.dto.ShortUrlResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UrlShortenerControllerIntegrationTest {

    @LocalServerPort
    private int port;

    private String baseUrl;
    private HttpClient httpClient;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        this.baseUrl = "http://localhost:" + port + "/api/v1/urls";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Test
    void createShortUrl_returnsCreatedAndBody() throws Exception {
        CreateShortUrlRequest request = new CreateShortUrlRequest();
        request.setOriginalUrl("https://example.com/page");
        request.setCustomAlias(null);
        request.setExpiresAt(null);

        String requestBody = objectMapper.writeValueAsString(request);

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(httpResponse.statusCode()).isEqualTo(HttpStatus.CREATED.value());
        ShortUrlResponse body = objectMapper.readValue(httpResponse.body(), ShortUrlResponse.class);
        assertThat(body).isNotNull();
        assertThat(body.getOriginalUrl()).isEqualTo("https://example.com/page");
        assertThat(body.getShortCode()).isNotNull();
        assertThat(body.getShortUrl()).contains(body.getShortCode());
    }

    @Test
    void createShortUrl_missingOriginalUrl_returnsBadRequest() throws Exception {
        // Send a JSON payload missing originalUrl field
        String payload = "{ \"customAlias\": \"alias-only\" }";

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(httpResponse.statusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}