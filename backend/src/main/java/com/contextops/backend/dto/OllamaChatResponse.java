
package com.contextops.backend.dto;

public record OllamaChatResponse(
        String model,
        OllamaChatMessage message,
        boolean done
) {}
