
package com.contextops.backend.service;

import org.springframework.stereotype.Service;

@Service
public class TextCleaningService {

    public String cleanText(String text) {

        if (text == null || text.isBlank()) {
            return "";
        }

        // Normalize Windows and old Mac line endings
        text = text.replace("\r\n", "\n")
                .replace("\r", "\n");

        // Remove unnecessary spaces and tabs
        text = text.replaceAll("[\\t ]+", " ");

        // Remove spaces at the beginning and end of each line
        text = text.replaceAll("(?m)^[ \\t]+|[ \\t]+$", "");

        // Replace 3 or more consecutive newlines with 2
        text = text.replaceAll("\\n{3,}", "\n\n");

        return text.trim();
    }
}
