package com.assignment.shortener.api;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.*;

public final class Models {
    private Models() {
    }

    public record CreateLinkRequest(@NotBlank @Size(max = 4096) String url,
            @Pattern(regexp = "^[A-Za-z0-9_-]{4,64}$") String customAlias, @Positive Long ttlSeconds,
            @Size(max = 120) String title) {
    }

    public record UpdateLinkRequest(@NotBlank @Size(max = 4096) String url, @Positive Long ttlSeconds,
            @Size(max = 120) String title, Boolean enabled) {
    }

    public record LinkResponse(String code, String shortUrl, String originalUrl, String ownerId, Instant createdAt,
            Instant expiresAt, boolean enabled, String title) {
    }

    public record ClickView(Instant clickedAt, String referrer, String userAgent) {
    }

    public record AnalyticsResponse(String code, long totalClicks, long clicks24h, List<ClickView> recentClicks,
            Map<String, Long> topReferrers) {
    }

    public record PageResponse<T> (List<T> items, int page, int size, long totalElements, int totalPages) {
    }

    public record ErrorResponse(Instant timestamp, int status, String code, String message, String path,
            String correlationId, Map<String, String> fieldErrors) {
    }

    public record CreateRunRequest(@NotBlank @Size(max = 20000) String requirement,
            @NotBlank @Size(max = 100) String requestedBy) {
    }

    public record DecisionRequest(@NotBlank String actor, @NotBlank String reason) {
    }

    public record RunResponse(UUID runId, String status, List<TaskResponse> tasks) {
    }

    public record TaskResponse(UUID taskId, String title, String risk, String status, String candidateOutput,
            String validationEvidence) {
    }

    public record AuditResponse(String action, String actor, Instant occurredAt, String details) {
    }
}
