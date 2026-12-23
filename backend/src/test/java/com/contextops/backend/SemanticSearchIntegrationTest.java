
package com.contextops.backend;

import com.contextops.backend.dto.SemanticSearchResult;
import com.contextops.backend.service.SemanticSearchService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
class SemanticSearchIntegrationTest {

    @Autowired
    private SemanticSearchService semanticSearchService;

    @Test
    void shouldFindRelevantChunksForUserQuestion() {

        // Arrange
        Long projectId = 5L;

        String question =
                "What technologies are used to build ContextOps?";

        // Act
        List<SemanticSearchResult> results =
                semanticSearchService.searchSimilarChunks(
                        projectId,
                        question,
                        5
                );

        // Assert
        assertFalse(
                results.isEmpty(),
                "Semantic search should return relevant chunks"
        );

        // Print retrieved results
        for (SemanticSearchResult result : results) {

            System.out.println("Chunk ID: " + result.chunkId());

            System.out.println("Document ID: " + result.documentId());

            System.out.println("Filename: " + result.filename());

            System.out.println("Chunk Index: " + result.chunkIndex());

            System.out.println("Content: " + result.content());

            System.out.println("--------------------------------");
        }
    }
}
