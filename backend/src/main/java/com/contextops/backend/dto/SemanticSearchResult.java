package com.contextops.backend.dto;

public record SemanticSearchResult(
        Long chunkId,
        Long documentId,
        String filename,
        Integer chunkIndex,
        String content,
        Double similarityScore
) {}