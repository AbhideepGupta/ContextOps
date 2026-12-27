
package com.contextops.backend.dto;

import java.util.List;

public record RagResponse(
        String question,
        String answer,
        List<SemanticSearchResult> sources
) {}
