package com.example.http2client.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ApiService {

    private final RestClient restClient;

    @Autowired
    public ApiService(RestClient restClient) {
        this.restClient = restClient;
    }

    public String callJsonPlaceholderApi() {
        try {
            ResponseEntity<String> response = restClient.get()
                    .uri("https://jsonplaceholder.typicode.com/posts/1")
                    .retrieve()
                    .toEntity(String.class);

            return "Status: " + response.getStatusCode() +
                   "\nHeaders: " + response.getHeaders() +
                   "\nBody: " + response.getBody();
        } catch (Exception e) {
            return "Error calling API: " + e.getMessage();
        }
    }

    public String callHttpBinApi() {
        try {
            ResponseEntity<String> response = restClient.get()
                    .uri("https://httpbin.org/get")
                    .header("User-Agent", "Spring-Boot-HTTP2-Client")
                    .retrieve()
                    .toEntity(String.class);

            return "Status: " + response.getStatusCode() +
                   "\nHeaders: " + response.getHeaders() +
                   "\nBody: " + response.getBody();
        } catch (Exception e) {
            return "Error calling API: " + e.getMessage();
        }
    }

    public String postToHttpBin(String data) {
        try {
            ResponseEntity<String> response = restClient.post()
                    .uri("https://httpbin.org/post")
                    .header("Content-Type", "application/json")
                    .body(data)
                    .retrieve()
                    .toEntity(String.class);

            return "Status: " + response.getStatusCode() +
                   "\nHeaders: " + response.getHeaders() +
                   "\nBody: " + response.getBody();
        } catch (Exception e) {
            return "Error posting to API: " + e.getMessage();
        }
    }
}