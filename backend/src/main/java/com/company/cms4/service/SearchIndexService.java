package com.company.cms4.service;

import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.repository.DocumentRepository.Document;
import com.company.cms4.repository.SearchIndexRepository;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class SearchIndexService {
    private final SearchIndexRepository searchIndexRepository;

    public SearchIndexService(SearchIndexRepository searchIndexRepository) {
        this.searchIndexRepository = searchIndexRepository;
    }

    public void onDocumentChanged(Document document) {
        if (document.getStatus() == DocumentStatus.PUBLISHED) {
            searchIndexRepository.markIndexed(document.getId(), "INDEXED");
        } else {
            searchIndexRepository.remove(document.getId());
        }
    }

    public SearchIndexStatus status() {
        var indexes = searchIndexRepository.list();
        long errors = indexes.stream().filter(index -> "ERROR".equals(index.status())).count();
        Instant latest = indexes.stream().map(SearchIndexRepository.SearchIndex::indexedAt).max(Instant::compareTo).orElse(null);
        return new SearchIndexStatus(indexes.size(), errors, latest, errors == 0 ? "NORMAL" : "ERROR");
    }

    public record SearchIndexStatus(int indexedDocuments, long errors, Instant lastIndexedAt, String status) {
    }
}
