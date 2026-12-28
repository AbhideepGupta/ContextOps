package com.contextops.backend.repository;

public interface DocumentChunkSearchProjection {

    Long getChunkId();

    Long getDocumentId();

    String getFilename();

    Integer getChunkIndex();

    String getContent();

    Double getSimilarityScore();
}