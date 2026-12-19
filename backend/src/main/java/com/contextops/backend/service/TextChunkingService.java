
package com.contextops.backend.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextChunkingService {

    private static final int CHUNK_SIZE = 1000;
    private static final int CHUNK_OVERLAP = 150;
    private static final int MIN_CHUNK_BOUNDARY = 500;


    private int findBoundary(String text, int start, int end) {

        int minBoundary = start + MIN_CHUNK_BOUNDARY;

        // 1. Prefer paragraph boundary
        int paragraphBoundary = text.lastIndexOf("\n\n", end);

        if (paragraphBoundary >= minBoundary) {
            return paragraphBoundary + 2;
        }

        // 2. Prefer sentence boundary
        int sentenceBoundary = Math.max(
                text.lastIndexOf(". ", end),
                Math.max(
                        text.lastIndexOf("? ", end),
                        text.lastIndexOf("! ", end)
                )
        );

        if (sentenceBoundary >= minBoundary) {
            return sentenceBoundary + 1;
        }

        // 3. Fall back to word boundary
        int wordBoundary = text.lastIndexOf(' ', end);

        if (wordBoundary >= minBoundary) {
            return wordBoundary;
        }

        // 4. Fall back to character boundary
        return end;
    }

    public List<String> chunkText(String text) {

        if (text == null || text.isBlank()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();

        int start = 0;
        int textLength = text.length();

        while (start < textLength) {

            int end = Math.min(
                    start + CHUNK_SIZE,
                    textLength
            );

            if (end < textLength) {
                end = findBoundary(text, start, end);
            }

            String chunk = text.substring(start, end).trim();

            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end == textLength) {
                break;
            }

            start = end - CHUNK_OVERLAP;
        }

        return chunks;
    }

}
