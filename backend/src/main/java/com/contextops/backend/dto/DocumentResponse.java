
package com.contextops.backend.dto;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,
        Long projectId,
        String filename,
        String contentType,
        Long fileSize,
        String status,
        LocalDateTime createdAt
) {}
