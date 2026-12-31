package com.example.react_project_server;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** 브라우저처럼 세션 쿠키를 유지하면서 실제 HTTP로 서버를 호출하는 테스트용 클라이언트. */
class ApiClient {

    record Response(int status, String body) {
        JsonNode json() {
            return MAPPER.readTree(body);
        }
    }

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private final CookieManager cookies = new CookieManager();
    private final HttpClient http = HttpClient.newBuilder().cookieHandler(cookies).build();
    private final String baseUrl;

    ApiClient(int port) {
        this.baseUrl = "http://localhost:" + port;
    }

    static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 12);
    }

    static ApiClient loggedIn(int port) throws Exception {
        ApiClient client = new ApiClient(port);
        String username = unique("user");
        client.post("/api/members/signup", Map.of("username", username, "password", "test-pass-1", "name", "테스터"));
        client.post("/api/members/login", Map.of("username", username, "password", "test-pass-1"));
        return client;
    }

    Response get(String path) throws Exception {
        return send(HttpRequest.newBuilder().GET(), path);
    }

    Response delete(String path) throws Exception {
        return send(HttpRequest.newBuilder().DELETE(), path);
    }

    Response post(String path, Object body) throws Exception {
        return send(HttpRequest.newBuilder().POST(json(body)), path);
    }

    Response put(String path, Object body) throws Exception {
        return send(HttpRequest.newBuilder().PUT(json(body)), path);
    }

    String sessionId() {
        return cookies.getCookieStore().getCookies().stream()
                .filter(cookie -> cookie.getName().equals("JSESSIONID"))
                .map(cookie -> cookie.getValue())
                .findFirst().orElse(null);
    }

    private static HttpRequest.BodyPublisher json(Object body) {
        return HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(body), StandardCharsets.UTF_8);
    }

    private Response send(HttpRequest.Builder request, String path) throws Exception {
        HttpResponse<String> response = http.send(
                request.uri(URI.create(baseUrl + path)).header("Content-Type", "application/json").build(),
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new Response(response.statusCode(), response.body());
    }

    /** 모든 작업을 같은 순간에 출발시키고 결과를 모은다. */
    static <T> List<T> runTogether(List<Callable<T>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<T>> futures = new ArrayList<>();
            for (Callable<T> task : tasks) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return task.call();
                }));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            pool.shutdownNow();
        }
    }
}
