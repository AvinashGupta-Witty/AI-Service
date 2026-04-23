package com.avinash.aiservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final DomainService domainService;

    public void store(String content) {

        String domain = domainService.detectDomain(content);

        List<String> chunks = split(content);

        for (String chunk : chunks) {
            List<Double> embedding = embeddingService.getEmbedding(chunk);
            vectorStoreService.store(chunk, embedding, domain);
        }

        log.info("Document stored. domain={}", domain);
    }

    private List<String> split(String text) {
        return List.of(text.split("\\."));
    }
}