
package com.contextops.backend.dto;

import java.util.List;

public record OllamaChatRequest(
        String model,
        List<OllamaChatMessage> messages,
        boolean stream
) {}
