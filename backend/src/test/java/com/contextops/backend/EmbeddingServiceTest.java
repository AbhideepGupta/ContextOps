
package com.contextops.backend;

import com.contextops.backend.service.EmbeddingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class EmbeddingServiceTest {

    private EmbeddingService embeddingService;
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {

        RestClient.Builder builder = RestClient.builder();

        mockServer = MockRestServiceServer
                .bindTo(builder)
                .build();

        embeddingService = new EmbeddingService(
                builder,
                "http://localhost:11434",
                "nomic-embed-text"
        );
    }

    // Test 1: Successfully generates embedding
    @Test
    void generateEmbedding_shouldReturnVector() {

        String vectorJson = IntStream.range(0, 768)
                .mapToObj(i -> "0.1")
                .collect(Collectors.joining(","));

        String responseJson =
                "{\"embeddings\":[[" + vectorJson + "]]}";

        mockServer.expect(requestTo(
                        "http://localhost:11434/api/embed"))
                .andExpect(method(org.springframework.http.HttpMethod.POST))
                .andRespond(withSuccess(
                        responseJson,
                        org.springframework.http.MediaType.APPLICATION_JSON
                ));

        List<Double> result =
                embeddingService.generateEmbedding("JWT authentication failure");

        assertEquals(768, result.size());
        assertEquals(0.1, result.get(0));

        mockServer.verify();
    }

    // Test 2: Rejects null input
    @Test
    void generateEmbedding_shouldRejectNullText() {

        assertThrows(
                IllegalArgumentException.class,
                () -> embeddingService.generateEmbedding(null)
        );
    }

    // Test 3: Rejects blank input
    @Test
    void generateEmbedding_shouldRejectBlankText() {

        assertThrows(
                IllegalArgumentException.class,
                () -> embeddingService.generateEmbedding("   ")
        );
    }

    // Test 4: Handles empty Ollama response
    @Test
    void generateEmbedding_shouldThrowWhenResponseIsEmpty() {

        mockServer.expect(requestTo(
                        "http://localhost:11434/api/embed"))
                .andRespond(withSuccess(
                        "{\"embeddings\":[]}",
                        org.springframework.http.MediaType.APPLICATION_JSON
                ));

        assertThrows(
                IllegalStateException.class,
                () -> embeddingService.generateEmbedding("Test text")
        );

        mockServer.verify();
    }
}
