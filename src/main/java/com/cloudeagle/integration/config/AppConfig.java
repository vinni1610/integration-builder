package com.cloudeagle.integration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableRetry  // Enable @Retryable annotation support
public class AppConfig {

    /**
     * RestTemplate bean for making HTTP calls
     * Configured with timeouts and error handling
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(10))  // 10 seconds to establish connection
                .setReadTimeout(Duration.ofSeconds(30))     // 30 seconds to read response
                .build();
    }

    /**
     * ObjectMapper bean for JSON processing
     * Configured to handle Java 8 date/time types
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Register module for Java 8 date/time support
        mapper.registerModule(new JavaTimeModule());

        // Don't write dates as timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Pretty print JSON in logs (optional, disable in production)
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        return mapper;
    }
}