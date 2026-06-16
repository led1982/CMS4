package com.company.cms4.dto;

import java.time.Instant;
import java.util.List;

public final class CommonResponses {
    private CommonResponses() {
    }

    public record FieldError(String field, String message) {
    }

    public record ErrorResponse(String code, String message, List<FieldError> fieldErrors, String traceId) {
    }

    public record PageMeta(int page, int size, long totalItems, int totalPages) {
    }

    public record ApiSuccess<T>(T data, Instant respondedAt) {
        public ApiSuccess(T data) {
            this(data, Instant.now());
        }
    }
}
