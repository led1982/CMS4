package com.company.cms4.dto;

import java.time.Instant;
import java.util.List;

public final class SearchDtos {
    private SearchDtos() {
    }

    public record SearchResult(
        String documentId,
        String title,
        String snippet,
        String folderPath,
        String author,
        boolean hasAttachments,
        Instant updatedAt,
        Instant publishedAt,
        double score
    ) {
    }

    public record SearchResponse(String query, String sort, int total, List<SearchResult> results) {
    }
}
