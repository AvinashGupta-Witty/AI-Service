package com.avinash.aiservice.service;

import com.avinash.aiservice.client.AIClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final AIClient aiClient;

    private final Map<String, List<Double>> cache = new HashMap<>();

    public List<Double> getEmbedding(String text) {

        if (cache.containsKey(text)) {
            log.debug("Embedding cache hit");
            return cache.get(text);
        }

        log.info("Generating embedding");
        List<Double> embedding = aiClient.createEmbedding(text);

        cache.put(text, embedding);
        return embedding;
    }
}
