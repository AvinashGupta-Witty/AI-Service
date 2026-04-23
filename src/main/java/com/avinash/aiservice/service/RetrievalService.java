package com.avinash.aiservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RetrievalService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    public List<String> retrieve(String query, String domain) {

        List<Double> queryEmbedding = embeddingService.getEmbedding(query);

        Map response = vectorStoreService.search(queryEmbedding, domain, 10);

        List<String> texts = extractTexts(response);

        return deduplicate(texts);
    }

    private List<String> extractTexts(Map response) {
        List<Map> docs = (List<Map>) ((Map) ((Map) response.get("data"))
                .get("Get")).get("Document");

        return docs.stream()
                .map(d -> (String) d.get("text"))
                .toList();
    }

    private List<String> deduplicate(List<String> texts) {

        List<String> result = new ArrayList<>();

        for (String text : texts) {

            boolean isDuplicate = false;

            for (String existing : result) {
                if (similarity(text, existing) > 0.90) {
                    isDuplicate = true;
                    break;
                }
            }

            if (!isDuplicate) {
                result.add(text);
            }

            if (result.size() == 3) break;
        }

        return result;
    }

    private double similarity(String a, String b) {

        List<Double> v1 = embeddingService.getEmbedding(a);
        List<Double> v2 = embeddingService.getEmbedding(b);

        return cosineSimilarity(v1, v2);
    }

    private double cosineSimilarity(List<Double> v1, List<Double> v2) {

        double dot = 0.0, normA = 0.0, normB = 0.0;

        for (int i = 0; i < v1.size(); i++) {
            dot += v1.get(i) * v2.get(i);
            normA += Math.pow(v1.get(i), 2);
            normB += Math.pow(v2.get(i), 2);
        }

        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }
}