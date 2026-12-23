
package com.contextops.backend;

import com.contextops.backend.entity.DocumentChunk;
import com.contextops.backend.repository.DocumentChunkRepository;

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
        List<DocumentChunk> results =
                documentChunkRepository.findSimilarChunks(
                        5L,
                        queryEmbedding,
                        5
                );

        // Assert
        assertFalse(results.isEmpty());

        assertTrue(
                results.stream().anyMatch(
                        chunk -> chunk.getId().equals(2L)
                )
        );

        assertNotNull(results.get(0).getEmbedding());
    }
}
