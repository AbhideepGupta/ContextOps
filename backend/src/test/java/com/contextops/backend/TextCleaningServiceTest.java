
package com.contextops.backend.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextCleaningServiceTest {

    private final TextCleaningService service =
            new TextCleaningService();

    @Test
    void shouldNormalizeWhitespace() {

        String input =
                "System   Architecture\n\n\n" +
                        "The     service    communicates\n" +
                        "with     the database.";

        String result = service.cleanText(input);

        assertEquals(
                "System Architecture\n\n" +
                        "The service communicates\n" +
                        "with the database.",
                result
        );
    }

    @Test
    void shouldReturnEmptyStringForNullOrBlankInput() {
        assertEquals("", service.cleanText(null));
        assertEquals("", service.cleanText("   "));
    }
}
