package com.company.cms.api;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

public final class ContractResponses {
    private ContractResponses() {
    }

    public static <T> Envelope<T> ok(T data, HttpServletRequest request) {
        return new Envelope<>(true, data, requestId(request));
    }

    public static <T> PageEnvelope<T> page(List<T> data, int page, int size, long totalElements, HttpServletRequest request) {
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);
        return new PageEnvelope<>(true, data, new ContractPageMeta(page, size, totalElements, totalPages), requestId(request));
    }

    public static OperationResponse operation(String message, HttpServletRequest request) {
        return new OperationResponse(true, message, requestId(request));
    }

    public static String requestId(HttpServletRequest request) {
        var header = request.getHeader("X-Request-Id");
        return header == null || header.isBlank() ? UUID.randomUUID().toString() : header;
    }

    public record Envelope<T>(boolean success, T data, String requestId) {
    }

    public record PageEnvelope<T>(boolean success, List<T> data, ContractPageMeta page, String requestId) {
    }

    public record ContractPageMeta(int page, int size, long totalElements, int totalPages) {
    }

    public record OperationResponse(boolean success, String message, String requestId) {
    }
}
