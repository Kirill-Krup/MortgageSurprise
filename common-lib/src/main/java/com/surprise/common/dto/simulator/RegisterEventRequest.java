package com.surprise.common.dto.simulator;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.Instant;
import java.util.Map;

@Builder
public record RegisterEventRequest(
        @NotBlank(message = "eventKey is required for idempotency")
        @Size(max = 128, message = "eventKey must not exceed 128 characters")
        String eventKey,

        @NotBlank(message = "documentHash is required")
        @Size(max = 64, message = "documentHash must not exceed 64 characters")
        String documentHash,

        @NotNull(message = "eventType is required")
        TrustEventType eventType,

        /**
         * Опциональная дельта; если не указана, вычисляется из конфигурации правил сервиса.
         */
        Integer delta,

        @NotBlank(message = "source is required")
        @Size(max = 64, message = "source must not exceed 64 characters")
        String source,

        Instant occurredAt,

        Map<String, Object> details
) {}
