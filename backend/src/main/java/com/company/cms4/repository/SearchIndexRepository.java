package com.company.cms4.repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class SearchIndexRepository {
    private final Map<String, SearchIndex> indexes = new ConcurrentHashMap<>();

    public SearchIndex markIndexed(String documentId, String status) {
        var index = new SearchIndex(documentId, status, Instant.now(), null);
        indexes.put(documentId, index);
        return index;
    }

    public SearchIndex markError(String documentId, String error) {
        var index = new SearchIndex(documentId, "ERROR", Instant.now(), error);
        indexes.put(documentId, index);
        return index;
    }

    public void remove(String documentId) {
        indexes.remove(documentId);
    }

    public List<SearchIndex> list() {
        return indexes.values().stream().toList();
    }

    public record SearchIndex(String documentId, String status, Instant indexedAt, String error) {
    }
}
