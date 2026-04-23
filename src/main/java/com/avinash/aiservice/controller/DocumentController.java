package com.avinash.aiservice.controller;

import com.avinash.aiservice.dto.DocumentRequest;
import com.avinash.aiservice.service.DocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/document")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    public String addDocument(@RequestBody DocumentRequest request) {
        documentService.store(request.getContent());
        return "Stored";
    }
}
