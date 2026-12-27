
package com.contextops.backend.controller;

import com.contextops.backend.dto.RagRequest;
import com.contextops.backend.dto.RagResponse;
import com.contextops.backend.service.RagService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping
    public RagResponse generateAnswer(
            @PathVariable Long projectId,
            @Valid @RequestBody RagRequest request) {

        int limit = request.limit() == null ? 5 : request.limit();

        return ragService.generateAnswer(
                projectId,
                request.question(),
                limit
        );
    }
}
