
package com.contextops.backend.service;

import com.contextops.backend.dto.OllamaChatMessage;
import com.contextops.backend.dto.OllamaChatRequest;
import com.contextops.backend.dto.OllamaChatResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
public class OllamaChatService {

    private final RestClient restClient;

    @Value("${app.ollama.chat-model:qwen2.5:7b}")
    private String chatModel;

    public OllamaChatService(
            RestClient.Builder restClientBuilder,
            @Value("${app.ollama.base-url}") String baseUrl) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public String generateAnswer(String systemPrompt, String userPrompt) {

        if (systemPrompt == null || systemPrompt.isBlank()) {
            throw new IllegalArgumentException(
                    "System prompt cannot be empty"
            );
        }

        if (userPrompt == null || userPrompt.isBlank()) {
            throw new IllegalArgumentException(
                    "User prompt cannot be empty"
            );
        }

        List<OllamaChatMessage> messages = List.of(
                new OllamaChatMessage("system", systemPrompt),
                new OllamaChatMessage("user", userPrompt)
        );

        OllamaChatRequest request = new OllamaChatRequest(
                chatModel,
                messages,
                false
        );

        OllamaChatResponse response = restClient.post()
                .uri("/api/chat")
                .body(request)
                .retrieve()
                .body(OllamaChatResponse.class);

        if (response == null ||
                response.message() == null ||
                response.message().content() == null ||
                response.message().content().isBlank()) {

            throw new IllegalStateException(
                    "Ollama returned an empty response"
            );
        }

        return response.message().content();
    }
}
