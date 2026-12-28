
package com.contextops.backend.repository;

import com.contextops.backend.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByDocumentIdOrderByChunkIndexAsc(Long documentId);

    void deleteByDocumentId(Long documentId);

    @Query(value = """
    SELECT
        dc.id AS "chunkId",
        dc.document_id AS "documentId",
        d.filename AS "filename",
        dc.chunk_index AS "chunkIndex",
        dc.content AS "content",
        (1 - (dc.embedding <=> CAST(:queryEmbedding AS vector)))
            AS "similarityScore"
    FROM document_chunks dc
    JOIN documents d ON dc.document_id = d.id
    WHERE d.project_id = :projectId
      AND dc.embedding IS NOT NULL
    ORDER BY dc.embedding <=> CAST(:queryEmbedding AS vector)
    LIMIT :limit
    """, nativeQuery = true)
    List<DocumentChunkSearchProjection> findSimilarChunks(
            @Param("projectId") Long projectId,
            @Param("queryEmbedding") String queryEmbedding,
            @Param("limit") int limit
    );
}
