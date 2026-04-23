package com.avinash.aiservice.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AIClient {

    private final Map<String, List<Double>> embeddingCache = new HashMap<>();
    private final WebClient webClient;

    @Value("${openai.api-key}")
    private String apiKey;

    public AIClient() {
        this.webClient = WebClient.create("https://api.openai.com");
    }

    public String callLLM(String message) {

        Map<String, Object> request = Map.of(
                "model", "gpt-4o-mini",
                "messages", List.of(
                        Map.of("role", "user", "content", message)
                )
        );

        return webClient.post()
                .uri("/v1/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    List<Map<String, Object>> choices =
                            (List<Map<String, Object>>) response.get("choices");

                    Map<String, Object> messageObj =
                            (Map<String, Object>) choices.get(0).get("message");

                    return (String) messageObj.get("content");
                })
                .block();
    }

    public List<Double> createEmbedding(String text) {

        // 1. Check cache first
        if (embeddingCache.containsKey(text)) {
            return embeddingCache.get(text);
        }

        // 2. Call OpenAI API
        Map<String, Object> request = Map.of(
                "model", "text-embedding-3-small",
                "input", text
        );

        List<Double> embedding = webClient.post()
                .uri("/v1/embeddings")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                    List<Map<String, Object>> data =
                            (List<Map<String, Object>>) response.get("data");

                    return (List<Double>) data.get(0).get("embedding");
                })
                .block();

        // 3. Store in cache
        embeddingCache.put(text, embedding);

        return embedding;
    }
}