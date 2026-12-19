
package com.contextops.backend;
import com.contextops.backend.service.TextChunkingService;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextChunkingServiceTest {

    private final TextChunkingService service =
            new TextChunkingService();

    @Test
    void shouldReturnEmptyListForNullOrBlankText() {
        assertEquals(List.of(), service.chunkText(null));
        assertEquals(List.of(), service.chunkText("   "));
    }

    @Test
    void shouldReturnSingleChunkForShortText() {

        String text = "ContextOps is an engineering intelligence platform.";

        List<String> chunks = service.chunkText(text);

        assertEquals(1, chunks.size());
        assertEquals(text, chunks.get(0));
    }

    @Test
    void shouldCreateMultipleChunksForLongText() {

        String text = "word ".repeat(500);

        List<String> chunks = service.chunkText(text);

        assertTrue(chunks.size() > 1);
    }

    @Test
    void shouldNotProduceEmptyChunks() {

        String text = "word ".repeat(500);

        List<String> chunks = service.chunkText(text);

        assertTrue(chunks.stream().noneMatch(String::isBlank));
    }
    @Test
    void shouldRespectChunkSize() {

        String text = "word ".repeat(500);

        List<String> chunks = service.chunkText(text);

        for (String chunk : chunks) {
            assertTrue(chunk.length() <= 1000);
        }
    }

    @Test
    void shouldPreserveOverlapBetweenChunks() {

        String text = "word ".repeat(500);

        List<String> chunks = service.chunkText(text);

        assertTrue(chunks.size() > 1);

        String firstChunk = chunks.get(0);
        String secondChunk = chunks.get(1);

        // The visible overlap is 149 characters because trim()
        // removes the leading space from the second chunk.
        String expectedOverlap = secondChunk.substring(0, 149);

        assertTrue(firstChunk.endsWith(expectedOverlap));
    }


    @Test
    void shouldPreferParagraphBoundary() {
        String text = "A".repeat(700)
                + "\n\n"
                + "B".repeat(700);

        List<String> chunks = service.chunkText(text);

        assertTrue(chunks.get(0).endsWith("A".repeat(20)));
        assertFalse(chunks.get(0).endsWith("A".repeat(700) + "B"));
    }

    @Test
    void shouldPreferSentenceBoundary() {
        String text = "A".repeat(700)
                + ". "
                + "B".repeat(700);

        List<String> chunks = service.chunkText(text);

        assertTrue(chunks.get(0).endsWith("."));
    }

}
