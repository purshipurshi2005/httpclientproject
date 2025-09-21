package com.example.http2client.config;

import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.http2.HttpVersionPolicy;
import org.apache.hc.core5.pool.PoolConcurrencyPolicy;
import org.apache.hc.core5.pool.PoolReusePolicy;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;


@Configuration
public class HttpClientConfig {

    @Bean
    public RestClient restClient() {
        try {
            var cm = PoolingHttpClientConnectionManagerBuilder.create()
                    .setPoolConcurrencyPolicy(PoolConcurrencyPolicy.STRICT)
                    .setConnPoolPolicy(PoolReusePolicy.LIFO)
                    .setMaxConnTotal(200)
                    .setMaxConnPerRoute(50)
                    .build();

            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(Timeout.ofSeconds(3))          // TCP connect timeout
                    .setConnectionRequestTimeout(Timeout.ofSeconds(2))// Pool wait timeout
                    .setResponseTimeout(Timeout.ofSeconds(10))        // Server response header timeout
                    .build();

            HttpClientBuilder builder = HttpClients.custom()
                    .setConnectionManager(cm)
                    .evictExpiredConnections()
                    .evictIdleConnections(Timeout.ofSeconds(30))
                    .setDefaultRequestConfig(requestConfig);

            CloseableHttpClient httpClient = builder.build();

            ClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory(httpClient);

            return RestClient.builder()
                    .requestFactory(factory)
                    .build();

        } catch (Exception e) {
            throw new RuntimeException("Failed to configure HTTP/2 client", e);
        }
    }
}