package com.avinash.aiservice.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VectorStoreService {

    private final WebClient weaviateClient = WebClient.create("http://localhost:8081");

    public void store(String text, List<Double> embedding, String domain) {

        Map<String, Object> body = Map.of(
                "class", "Document",
                "properties", Map.of(
                        "text", text,
                        "domain", domain
                ),
                "vector", embedding
        );

        weaviateClient.post()
                .uri("/v1/objects")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        log.info("Stored vector. domain={}", domain);
    }

    public Map search(List<Double> embedding, String domain, int limit) {

        String query = "{ Get { Document(nearVector: {vector: " + embedding + "}, " +
                "where: { path: [\"domain\"], operator: Equal, valueText: \"" + domain + "\" }, " +
                "limit: " + limit + ") { text } } }";

        return weaviateClient.post()
                .uri("/v1/graphql")
                .bodyValue(Map.of("query", query))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}
