package com.avinash.aiservice.service;

import com.avinash.aiservice.client.AIClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DomainService {

    private final AIClient aiClient;

    public String detectDomain(String text) {

        String prompt = """
                Classify the domain of this text.
                Return ONLY one word from: tech, finance, health, politics, general
                
                Text:
                %s
                """.formatted(text);

        return aiClient.callLLM(prompt)
                .trim()
                .toLowerCase();
    }
}
