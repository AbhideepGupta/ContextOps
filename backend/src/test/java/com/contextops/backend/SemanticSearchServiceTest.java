
package com.contextops.backend;

import com.contextops.backend.dto.SemanticSearchResult;
import com.contextops.backend.repository.DocumentChunkRepository;
import com.contextops.backend.repository.DocumentChunkSearchProjection;
import com.contextops.backend.service.EmbeddingService;
import com.contextops.backend.service.SemanticSearchService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SemanticSearchServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private DocumentChunkRepository documentChunkRepository;

    @InjectMocks
    private SemanticSearchService semanticSearchService;

    private List<Double> mockEmbedding;

    @BeforeEach
    void setUp() {
        mockEmbedding = new ArrayList<>(
                Collections.nCopies(768, 0.1)
        );
    }

    @Test
    void searchSimilarChunks_shouldReturnMatchingChunks() {

        Long projectId = 5L;
        String question = "Why is JWT authentication failing?";

        // Mock the projection returned by the repository
        DocumentChunkSearchProjection chunk =
                mock(DocumentChunkSearchProjection.class);

        when(chunk.getChunkId()).thenReturn(10L);
        when(chunk.getDocumentId()).thenReturn(9L);
        when(chunk.getFilename()).thenReturn("authentication-guide.pdf");
        when(chunk.getChunkIndex()).thenReturn(0);
        when(chunk.getContent()).thenReturn(
                "JWT authentication failures can occur due to invalid tokens."
        );
        when(chunk.getSimilarityScore()).thenReturn(0.89);

        List<DocumentChunkSearchProjection> expectedChunks =
                List.of(chunk);

        when(embeddingService.generateEmbedding(
                "search_query: " + question
        )).thenReturn(mockEmbedding);

        when(documentChunkRepository.findSimilarChunks(
                eq(projectId),
                anyString(),
                eq(5)
        )).thenReturn(expectedChunks);

        List<SemanticSearchResult> result =
                semanticSearchService.searchSimilarChunks(
                        projectId,
                        question,
                        5
                );

        // Verify returned result
        assertEquals(1, result.size());

        assertEquals(10L, result.get(0).chunkId());
        assertEquals(9L, result.get(0).documentId());
        assertEquals("authentication-guide.pdf", result.get(0).filename());
        assertEquals(0, result.get(0).chunkIndex());

        assertEquals(
                "JWT authentication failures can occur due to invalid tokens.",
                result.get(0).content()
        );

        // Verify similarity score
        assertEquals(0.89, result.get(0).similarityScore());

        verify(embeddingService).generateEmbedding(
                "search_query: " + question
        );

        verify(documentChunkRepository).findSimilarChunks(
                eq(projectId),
                anyString(),
                eq(5)
        );
    }

    @Test
    void searchSimilarChunks_shouldRejectNullProjectId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.searchSimilarChunks(
                        null,
                        "JWT authentication",
                        5
                )
        );

        verifyNoInteractions(embeddingService, documentChunkRepository);
    }

    @Test
    void searchSimilarChunks_shouldRejectBlankQuestion() {

        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.searchSimilarChunks(
                        5L,
                        "   ",
                        5
                )
        );

        verifyNoInteractions(embeddingService, documentChunkRepository);
    }

    @Test
    void searchSimilarChunks_shouldRejectInvalidLimit() {

        assertThrows(
                IllegalArgumentException.class,
                () -> semanticSearchService.searchSimilarChunks(
                        5L,
                        "JWT authentication",
                        0
                )
        );

        verifyNoInteractions(embeddingService, documentChunkRepository);
    }
}
