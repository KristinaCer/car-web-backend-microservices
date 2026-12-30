package com.kristina.vehicles.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * HTTP clients for the other services. The timeouts stop a slow service from blocking this one.
 */
@Configuration
class ClientConfig {

    @Bean
    RestClient mapsRestClient(@Value("${maps.endpoint}") String endpoint) {
        return restClient(endpoint);
    }

    @Bean
    RestClient pricingRestClient(@Value("${pricing.endpoint}") String endpoint) {
        return restClient(endpoint);
    }

    private static RestClient restClient(String endpoint) {
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(2));
        requests.setReadTimeout(Duration.ofSeconds(3));
        return RestClient.builder().baseUrl(endpoint).requestFactory(requests).build();
    }
}
