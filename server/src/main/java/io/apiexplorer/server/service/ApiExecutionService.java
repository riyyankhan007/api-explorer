package io.apiexplorer.server.service;

import io.apiexplorer.server.dto.ExecuteRequestDto;
import io.apiexplorer.server.dto.ExecuteResponseDto;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

@Service
public class ApiExecutionService {

    private final HttpClient httpClient;

    public ApiExecutionService() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public ExecuteResponseDto execute(
            ExecuteRequestDto request
    ) {
        validateRequest(request);

        try {

            HttpRequest.Builder requestBuilder =
                    HttpRequest.newBuilder()
                            .uri(URI.create(request.url()))
                            .timeout(Duration.ofSeconds(30));

            /*
             * HEADERS
             */
            if (request.headers() != null) {

                for (Map.Entry<String, String> header
                        : request.headers().entrySet()) {

                    requestBuilder.header(
                            header.getKey(),
                            header.getValue()
                    );
                }
            }
            /*
             * AUTHENTICATION
             */
            if (request.auth() != null && request.auth().type() != null) {

                switch (request.auth().type()) {

                    case BEARER -> {
                        if (request.auth().token() != null &&
                                !request.auth().token().isBlank()) {

                            requestBuilder.header(
                                    "Authorization",
                                    "Bearer " + request.auth().token()
                            );
                        }
                    }

                    case BASIC -> {
                        if (request.auth().username() != null &&
                                request.auth().password() != null) {

                            String credentials =
                                    request.auth().username() + ":" + request.auth().password();

                            String encoded =
                                    java.util.Base64.getEncoder()
                                            .encodeToString(credentials.getBytes());

                            requestBuilder.header(
                                    "Authorization",
                                    "Basic " + encoded
                            );
                        }
                    }

                    case API_KEY -> {
                        if (request.auth().apiKeyName() != null &&
                                request.auth().apiKeyValue() != null) {

                            requestBuilder.header(
                                    request.auth().apiKeyName(),
                                    request.auth().apiKeyValue()
                            );
                        }
                    }

                    case NONE -> {
                        // No authentication
                    }
                }
            }

            /*
             * HTTP METHOD + BODY
             */
            String method =
                    request.method().toUpperCase();

            String body =
                    request.body() != null
                            ? request.body()
                            : "";

            switch (method) {

                case "GET" ->
                        requestBuilder.GET();

                case "DELETE" ->
                        requestBuilder.DELETE();

                case "POST" ->
                        requestBuilder.POST(
                                HttpRequest.BodyPublishers
                                        .ofString(body)
                        );

                case "PUT" ->
                        requestBuilder.PUT(
                                HttpRequest.BodyPublishers
                                        .ofString(body)
                        );

                case "PATCH" ->
                        requestBuilder.method(
                                "PATCH",
                                HttpRequest.BodyPublishers
                                        .ofString(body)
                        );

                default ->
                        requestBuilder.method(
                                method,
                                body.isEmpty()
                                        ? HttpRequest.BodyPublishers
                                        .noBody()
                                        : HttpRequest.BodyPublishers
                                        .ofString(body)
                        );
            }

            HttpRequest httpRequest =
                    requestBuilder.build();

            /*
             * EXECUTE + MEASURE RESPONSE TIME
             */
            long startTime =
                    System.nanoTime();

            HttpResponse<String> response =
                    httpClient.send(
                            httpRequest,
                            HttpResponse.BodyHandlers.ofString()
                    );

            long durationMs =
                    (System.nanoTime() - startTime)
                            / 1_000_000;

            return new ExecuteResponseDto(
                    response.statusCode(),
                    response.headers().map(),
                    response.body(),
                    durationMs
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid request URL: " + request.url(),
                    e
            );

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to connect to target API",
                    e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                    "API request was interrupted",
                    e
            );
        }
    }

    private void validateRequest(
            ExecuteRequestDto request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request must not be null"
            );
        }

        if (request.method() == null
                || request.method().isBlank()) {

            throw new IllegalArgumentException(
                    "HTTP method must not be blank"
            );
        }

        if (request.url() == null
                || request.url().isBlank()) {

            throw new IllegalArgumentException(
                    "Request URL must not be blank"
            );
        }

        URI uri;

        try {
            uri = URI.create(request.url());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid request URL"
            );
        }

        String scheme = uri.getScheme();

        if (!"http".equalsIgnoreCase(scheme)
                && !"https".equalsIgnoreCase(scheme)) {

            throw new IllegalArgumentException(
                    "Only HTTP and HTTPS URLs are supported"
            );
        }
    }
}