package com.example.http2client.controller;

import com.example.http2client.service.ApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/test")
public class TestController {

    private final ApiService apiService;
    private final RestClient restClient;

    @Autowired
    public TestController(ApiService apiService, RestClient restClient) {
        this.apiService = apiService;
        this.restClient = restClient;
    }

    @GetMapping("/jsonplaceholder")
    public String testJsonPlaceholder() {
        return apiService.callJsonPlaceholderApi();
    }

    @GetMapping("/httpbin")
    public String testHttpBin() {
        return apiService.callHttpBinApi();
    }

    @PostMapping("/httpbin")
    public String testHttpBinPost(@RequestBody String data) {
        return apiService.postToHttpBin(data);
    }

    @GetMapping("/health")
    public String health() {
        return "HTTP/2 Spring Boot application is running!";
    }

    @GetMapping("/test-goaway")
    public String testGoAway(@RequestParam(defaultValue = "50") int requests,
                           @RequestParam(defaultValue = "10") int threads) {
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < requests; i++) {
            final int requestId = i;
            executor.submit(() -> {
                try {
                    // Using httpbin.org which supports HTTP/2
                    String response = restClient.get()
                        .uri("https://httpbin.org/delay/1")
                        .retrieve()
                        .body(String.class);

                    successCount.incrementAndGet();
                    System.out.println("Request " + requestId + " completed successfully");

                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.out.println("Request " + requestId + " failed: " + e.getMessage());
                }
            });
        }

        executor.shutdown();

        // Wait a moment for initial requests to start
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long elapsed = System.currentTimeMillis() - startTime;

        return String.format("Started %d concurrent HTTP/2 requests using %d threads. " +
                           "Check logs for results. Elapsed: %dms",
                           requests, threads, elapsed);
    }

    @GetMapping("/test-goaway-fast")
    public String testGoAwayFast() {
        ExecutorService executor = Executors.newFixedThreadPool(20);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();

        // Send 100 rapid requests to trigger potential GOAWAY
        for (int i = 0; i < 100; i++) {
            final int requestId = i;
            executor.submit(() -> {
                try {
                    // Using JSONPlaceholder which supports HTTP/2
                    String response = restClient.get()
                        .uri("https://jsonplaceholder.typicode.com/posts/" + (requestId % 100 + 1))
                        .retrieve()
                        .body(String.class);

                    successCount.incrementAndGet();
                    System.out.println("Fast request " + requestId + " completed");

                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.out.println("Fast request " + requestId + " failed: " + e.getMessage());
                }
            });
        }

        executor.shutdown();
        long elapsed = System.currentTimeMillis() - startTime;

        return String.format("Started 100 rapid HTTP/2 requests. Elapsed: %dms. " +
                           "Success: %d, Errors: %d",
                           elapsed, successCount.get(), errorCount.get());
    }
}