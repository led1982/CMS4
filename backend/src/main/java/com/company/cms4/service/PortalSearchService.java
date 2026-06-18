package com.company.cms4.service;

import com.company.cms4.dto.SearchDtos.SearchResponse;
import com.company.cms4.dto.SearchDtos.SearchResult;
import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.DocumentSearchRepository;
import com.company.cms4.repository.FolderRepository;
import java.util.Comparator;
import org.springframework.stereotype.Service;

@Service
public class PortalSearchService {
    private final DocumentSearchRepository documentSearchRepository;
    private final FolderRepository folderRepository;
    private final PortalFolderService portalFolderService;
    private final AttachmentRepository attachmentRepository;

    public PortalSearchService(
        DocumentSearchRepository documentSearchRepository,
        FolderRepository folderRepository,
        PortalFolderService portalFolderService,
        AttachmentRepository attachmentRepository
    ) {
        this.documentSearchRepository = documentSearchRepository;
        this.folderRepository = folderRepository;
        this.portalFolderService = portalFolderService;
        this.attachmentRepository = attachmentRepository;
    }

    public SearchResponse search(String query, String sort) {
        var results = documentSearchRepository.search(query).stream()
            .filter(result -> portalFolderService.isFolderVisible(result.document().getFolderId()))
            .map(result -> {
                var document = result.document();
                var folder = folderRepository.get(document.getFolderId());
                return new SearchResult(
                    document.getId(),
                    document.getTitle(),
                    snippet(document.getBodyPlainText(), query),
                    folder.getPath(),
                    document.getCreatedBy(),
                    !attachmentRepository.listByDocument(document.getId()).isEmpty(),
                    document.getUpdatedAt(),
                    document.getPublishedAt(),
                    result.score()
                );
            })
            .sorted("latest".equalsIgnoreCase(sort) ? Comparator.comparing(SearchResult::publishedAt, Comparator.nullsLast(Comparator.reverseOrder())) : Comparator.comparing(SearchResult::score).reversed())
            .toList();
        return new SearchResponse(query == null ? "" : query, sort == null || sort.isBlank() ? "relevance" : sort, results.size(), results);
    }

    private String snippet(String body, String query) {
        if (body == null || body.isBlank()) {
            return "";
        }
        if (query == null || query.isBlank()) {
            return body.length() > 160 ? body.substring(0, 160) + "..." : body;
        }
        var lower = body.toLowerCase(java.util.Locale.ROOT);
        int index = lower.indexOf(query.toLowerCase(java.util.Locale.ROOT));
        if (index < 0) {
            return body.length() > 160 ? body.substring(0, 160) + "..." : body;
        }
        int start = Math.max(0, index - 60);
        int end = Math.min(body.length(), index + query.length() + 100);
        return (start > 0 ? "..." : "") + body.substring(start, end) + (end < body.length() ? "..." : "");
    }
}
