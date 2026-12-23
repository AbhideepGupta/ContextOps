
package com.contextops.backend.service;

import com.contextops.backend.dto.SemanticSearchResult;
import com.contextops.backend.entity.DocumentChunk;
import com.contextops.backend.repository.DocumentChunkRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SemanticSearchService {

    private final EmbeddingService embeddingService;
    private final DocumentChunkRepository documentChunkRepository;

    public SemanticSearchService(
            EmbeddingService embeddingService,
            DocumentChunkRepository documentChunkRepository) {

        this.embeddingService = embeddingService;
        this.documentChunkRepository = documentChunkRepository;
    }

    @Transactional(readOnly = true)
    public List<SemanticSearchResult> searchSimilarChunks(
            Long projectId, String question, int limit) {

        // Validate project ID
        if (projectId == null) {
            throw new IllegalArgumentException("Project ID cannot be null");
        }

        // Validate question
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty");
        }

        // Validate result limit
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than zero");
        }

        // Generate embedding for the user's question
        List<Double> embeddingValues =
                embeddingService.generateEmbedding("search_query: " + question);

        String queryEmbedding = embeddingValues.toString();

        // Retrieve the most similar document chunks
        List<DocumentChunk> chunks =
                documentChunkRepository.findSimilarChunks(
                        projectId,
                        queryEmbedding,
                        limit
                );

        // Convert entities into response DTOs
        return chunks.stream()
                .map(chunk -> new SemanticSearchResult(
                        chunk.getId(),
                        chunk.getDocument().getId(),
                        chunk.getDocument().getFilename(),
                        chunk.getChunkIndex(),
                        chunk.getContent()
                ))
                .toList();
    }
}
