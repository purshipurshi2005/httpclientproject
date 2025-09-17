package com.example.http2client;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Http2ClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(Http2ClientApplication.class, args);
        System.out.println("HTTP/2 Spring Boot Application started!");
        System.out.println("Test endpoints:");
        System.out.println("- GET  http://localhost:8080/test/health");
        System.out.println("- GET  http://localhost:8080/test/jsonplaceholder");
        System.out.println("- GET  http://localhost:8080/test/httpbin");
        System.out.println("- POST http://localhost:8080/test/httpbin");
    }
}