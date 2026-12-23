package com.contextops.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SemanticSearchRequest(

        @NotBlank(message = "Question cannot be empty")
        String question,

        @Min(value = 1, message = "Limit must be at least 1")
        @Max(value = 20, message = "Limit cannot exceed 20")
        Integer limit

) {}