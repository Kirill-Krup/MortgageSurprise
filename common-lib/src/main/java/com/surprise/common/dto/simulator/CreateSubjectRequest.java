package com.surprise.common.dto.simulator;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record CreateSubjectRequest(
        @NotNull(message = "Document type is required")
        DocumentType documentType,

        @NotBlank(message = "Document hash is required")
        @Size(max = 64, message = "Document hash must not exceed 64 characters")
        String documentHash,

        @Min(value = 0, message = "Initial score must be at least 0")
        @Max(value = 1000, message = "Initial score must not exceed 1000")
        Integer initialScore
) {}
