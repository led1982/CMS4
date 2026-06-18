package com.company.cms4.service;

import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.repository.DocumentRepository.Document;
import com.company.cms4.repository.DocumentRepository.DocumentStatusHistory;
import com.company.cms4.repository.DocumentRepository.DocumentVersion;
import org.springframework.stereotype.Service;

@Service
public class DocumentHistoryService {
    private final DocumentRepository documentRepository;

    public DocumentHistoryService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public DocumentVersion version(Document document, String actor, String changeNote) {
        return documentRepository.appendVersion(document, actor, changeNote == null || changeNote.isBlank() ? "Saved content" : changeNote);
    }

    public DocumentStatusHistory status(String documentId, DocumentStatus from, DocumentStatus to, String reason, String actor) {
        return documentRepository.appendHistory(documentId, from, to, reason, actor);
    }
}
