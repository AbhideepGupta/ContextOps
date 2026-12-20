package com.contextops.backend.dto;

public record OllamaEmbeddingRequest(
        String model,
        String input
) {
}