package com.company.cms4.repository;

import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.repository.DocumentRepository.Document;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentSearchRepository {
    private final DocumentRepository documentRepository;

    public DocumentSearchRepository(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<ScoredDocument> search(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return documentRepository.list().stream()
            .filter(document -> document.getStatus() == DocumentStatus.PUBLISHED)
            .map(document -> new ScoredDocument(document, score(document, normalized)))
            .filter(result -> normalized.isBlank() || result.score() > 0)
            .sorted(Comparator.comparing(ScoredDocument::score).reversed().thenComparing(result -> result.document().getPublishedAt(), Comparator.nullsLast(Comparator.reverseOrder())))
            .toList();
    }

    private double score(Document document, String query) {
        if (query.isBlank()) {
            return 1;
        }
        String title = document.getTitle().toLowerCase(Locale.ROOT);
        String summary = (document.getSummary() == null ? "" : document.getSummary()).toLowerCase(Locale.ROOT);
        String body = (document.getBodyPlainText() == null ? "" : document.getBodyPlainText()).toLowerCase(Locale.ROOT);
        double score = 0;
        if (title.contains(query)) {
            score += 5;
        }
        if (summary.contains(query)) {
            score += 3;
        }
        if (body.contains(query)) {
            score += 1;
        }
        return score;
    }

    public record ScoredDocument(Document document, double score) {
    }
}
