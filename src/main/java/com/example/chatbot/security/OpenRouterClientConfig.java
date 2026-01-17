package com.example.chatbot.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OpenRouterClientConfig {

    @Bean("openRouterRestClient")
    public RestClient openRouterRestClient(
            @Value("${openrouter.apiKey}") String apiKey,
            @Value("${openrouter.referer:http://localhost}") String referer,
            @Value("${openrouter.title:ChatbotPlatform}") String title
    ) {
        return RestClient.builder()
                .baseUrl("https://openrouter.ai/api/v1")
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("HTTP-Referer", referer)
                .defaultHeader("X-Title", title)
                .build();
    }
}