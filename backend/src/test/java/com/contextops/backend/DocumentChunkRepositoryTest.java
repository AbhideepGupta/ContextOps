
package com.contextops.backend;

import com.contextops.backend.entity.DocumentChunk;
import com.contextops.backend.repository.DocumentChunkRepository;
import com.contextops.backend.repository.DocumentChunkSearchProjection;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class DocumentChunkRepositoryTest {

    @Autowired
    private DocumentChunkRepository documentChunkRepository;

    @Test
    void findSimilarChunks_shouldReturnMatchingChunks() {

        // Arrange: retrieve the existing chunk
        DocumentChunk existingChunk =
                documentChunkRepository.findById(2L)
                        .orElseThrow();

        assertNotNull(existingChunk.getEmbedding());

        // Use its existing embedding as the search vector
        String queryEmbedding =
                Arrays.toString(existingChunk.getEmbedding());

        // Act: search within project 5
        List<DocumentChunkSearchProjection> results =
                documentChunkRepository.findSimilarChunks(
                        5L,
                        queryEmbedding,
                        5
                );

        // Assert
        assertFalse(results.isEmpty());

        assertTrue(
                results.stream().anyMatch(
                        chunk -> chunk.getChunkId().equals(2L)
                )
        );

        // Verify similarity score
        assertNotNull(results.get(0).getSimilarityScore());

        assertTrue(
                results.get(0).getSimilarityScore() >= 0.0
                        && results.get(0).getSimilarityScore() <= 1.0
        );

        // The query vector is the same as chunk 2's embedding,
        // so its cosine similarity should be approximately 1.
        DocumentChunkSearchProjection matchingChunk =
                results.stream()
                        .filter(chunk -> chunk.getChunkId().equals(2L))
                        .findFirst()
                        .orElseThrow();

        assertEquals(
                1.0,
                matchingChunk.getSimilarityScore(),
                0.001
        );
    }
}
