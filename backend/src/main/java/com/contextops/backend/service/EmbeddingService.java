
package com.contextops.backend.service;

import com.contextops.backend.dto.OllamaEmbeddingRequest;
import com.contextops.backend.dto.OllamaEmbeddingResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class EmbeddingService {

    private final RestClient restClient;
    private final String embeddingModel;

    public EmbeddingService(
            RestClient.Builder restClientBuilder,
            @Value("${app.ollama.base-url}") String baseUrl,
            @Value("${app.ollama.embedding-model}") String embeddingModel
    ) {
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();

        this.embeddingModel = embeddingModel;
    }

    public List<Double> generateEmbedding(String text) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Text cannot be null or blank"
            );
        }

        OllamaEmbeddingRequest request =
                new OllamaEmbeddingRequest(
                        embeddingModel,
                        text
                );

        OllamaEmbeddingResponse response = restClient.post()
                .uri("/api/embed")
                .body(request)
                .retrieve()
                .body(OllamaEmbeddingResponse.class);

        if (response == null
                || response.embeddings() == null
                || response.embeddings().isEmpty()) {

            throw new IllegalStateException(
                    "Ollama returned an empty embedding"
            );
        }

        List<Double> embedding = response.embeddings().get(0);

        if (embedding.size() != 768) {
            throw new IllegalStateException(
                    "Unexpected embedding dimensions: "
                            + embedding.size()
            );
        }

        return embedding;
    }
}
