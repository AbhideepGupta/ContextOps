package com.contextops.backend.dto;

import java.util.List;

public record OllamaEmbeddingResponse(
        List<List<Double>> embeddings
) {
}