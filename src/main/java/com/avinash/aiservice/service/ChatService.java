package com.avinash.aiservice.service;

import com.avinash.aiservice.client.AIClient;
import com.avinash.aiservice.dto.ChatRequest;
import com.avinash.aiservice.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final RetrievalService retrievalService;
    private final DomainService domainService;
    private final AIClient aiClient;

    public ChatResponse process(ChatRequest request) {

        String domain = domainService.detectDomain(request.getMessage());

        List<String> context = retrievalService.retrieve(request.getMessage(), domain);

        String prompt = buildPrompt(context, request.getMessage());

        String reply = aiClient.callLLM(prompt);

        return new ChatResponse(reply);
    }

    private String buildPrompt(List<String> context, String question) {
        return """
                You are an expert backend engineer.
                
                Use ONLY the provided context to answer the question.
                
                Rules:
                1. Do NOT use outside knowledge
                2. If answer is not in context, say: "I don't know based on the provided context"
                3. Keep answer clear and structured
                4. Avoid repetition
                5. Use bullet points only when appropriate and use para if single
                
                Context:
                %s
                
                Question:
                %s
                
                Answer:
                """.formatted(context, question);
    }
}