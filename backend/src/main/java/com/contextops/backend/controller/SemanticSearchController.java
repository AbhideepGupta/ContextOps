
package com.contextops.backend.controller;

import com.contextops.backend.dto.SemanticSearchRequest;
import com.contextops.backend.dto.SemanticSearchResult;
import com.contextops.backend.service.SemanticSearchService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/search")
public class SemanticSearchController {

    private final SemanticSearchService semanticSearchService;

    public SemanticSearchController(
            SemanticSearchService semanticSearchService) {
        this.semanticSearchService = semanticSearchService;
    }

    @PostMapping
    public List<SemanticSearchResult> search(
            @PathVariable Long projectId,
            @Valid @RequestBody SemanticSearchRequest request) {

        int limit = request.limit() == null ? 5 : request.limit();

        return semanticSearchService.searchSimilarChunks(
                projectId,
                request.question(),
                limit
        );
    }
}
