package com.shaurya;

import com.google.gson.Gson;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ApiService {

    private static final int MAX_RETRIES = 3;
    private static final long RETRY_DELAY_MS = 3000;

    private final HttpClient httpClient;
    private final Gson gson;
    private final String baseUrl;
    private final String regNo;

    public ApiService(String baseUrl, String regNo) {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
        this.gson = new Gson();
        this.baseUrl = baseUrl;
        this.regNo = regNo;
    }

    // Package-private constructor for testing with a custom HttpClient
    ApiService(String baseUrl, String regNo, HttpClient httpClient) {
        this.httpClient = httpClient;
        this.gson = new Gson();
        this.baseUrl = baseUrl;
        this.regNo = regNo;
    }

    public List<Models.QuizEvent> fetchQuizEvents(int poll) throws IOException, InterruptedException {
        String url = String.format("%s/quiz/messages?regNo=%s&poll=%d", baseUrl, regNo, poll);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .header("Accept", "application/json")
            .build();

        HttpResponse<String> response = sendWithRetry(request);

        if (response.statusCode() != 200) {
            throw new IOException("HTTP error: " + response.statusCode());
        }

        ApiResponse apiResponse = gson.fromJson(response.body(), ApiResponse.class);
        if (apiResponse == null || apiResponse.events == null) {
            return Collections.emptyList();
        }
        return Arrays.asList(apiResponse.events);
    }

    public Models.SubmissionResponse submitLeaderboard(List<Models.LeaderboardEntry> leaderboard)
            throws IOException, InterruptedException {
        String url = String.format("%s/quiz/submit", baseUrl);

        String jsonBody = gson.toJson(Map.of(
            "regNo", regNo,
            "leaderboard", leaderboard
        ));

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .build();

        HttpResponse<String> response = sendWithRetry(request);

        if (response.statusCode() != 200 && response.statusCode() != 201) {
            throw new IOException("HTTP error: " + response.statusCode());
        }

        System.out.println("Submission raw response [" + response.statusCode() + "]: " + response.body());
        Models.SubmissionResponse result = gson.fromJson(response.body(), Models.SubmissionResponse.class);
        return result != null ? result : new Models.SubmissionResponse();
    }

    private HttpResponse<String> sendWithRetry(HttpRequest request) throws IOException, InterruptedException {
        IOException lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                // Retry on 502/503 server errors
                if (response.statusCode() == 502 || response.statusCode() == 503) {
                    System.err.println("Server error " + response.statusCode() + ", retry " + attempt + "/" + MAX_RETRIES);
                    if (attempt < MAX_RETRIES) Thread.sleep(RETRY_DELAY_MS);
                    continue;
                }
                return response;
            } catch (IOException e) {
                lastException = e;
                System.err.println("Request failed: " + e.getMessage() + ", retry " + attempt + "/" + MAX_RETRIES);
                if (attempt < MAX_RETRIES) Thread.sleep(RETRY_DELAY_MS);
            }
        }
        if (lastException != null) throw lastException;
        throw new IOException("Max retries exceeded");
    }

    private static class ApiResponse {
        Models.QuizEvent[] events;
    }
}
