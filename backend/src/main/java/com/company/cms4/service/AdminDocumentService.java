package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.DocumentCreateRequest;
import com.company.cms4.dto.DocumentDtos.DocumentDetail;
import com.company.cms4.dto.DocumentDtos.DocumentMoveRequest;
import com.company.cms4.dto.DocumentDtos.DocumentStatusChangeRequest;
import com.company.cms4.dto.DocumentDtos.DocumentSummary;
import com.company.cms4.dto.DocumentDtos.DocumentUpdateRequest;
import com.company.cms4.dto.DocumentDtos.ReorderRequest;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.repository.DocumentRepository.Document;
import com.company.cms4.repository.FolderRepository;
import com.company.cms4.security.CmsPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class AdminDocumentService {
    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final AttachmentRepository attachmentRepository;
    private final PortalFolderService portalFolderService;
    private final MarkdownRenderingService markdownRenderingService;
    private final DocumentHistoryService documentHistoryService;
    private final SearchIndexService searchIndexService;
    private final AuditLogService auditLogService;

    public AdminDocumentService(
        DocumentRepository documentRepository,
        FolderRepository folderRepository,
        AttachmentRepository attachmentRepository,
        PortalFolderService portalFolderService,
        MarkdownRenderingService markdownRenderingService,
        DocumentHistoryService documentHistoryService,
        SearchIndexService searchIndexService,
        AuditLogService auditLogService
    ) {
        this.documentRepository = documentRepository;
        this.folderRepository = folderRepository;
        this.attachmentRepository = attachmentRepository;
        this.portalFolderService = portalFolderService;
        this.markdownRenderingService = markdownRenderingService;
        this.documentHistoryService = documentHistoryService;
        this.searchIndexService = searchIndexService;
        this.auditLogService = auditLogService;
    }

    public List<DocumentSummary> list(CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return documentRepository.list().stream().map(this::summary).toList();
    }

    public DocumentDetail get(String documentId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return detail(documentRepository.get(documentId));
    }

    public DocumentSummary create(DocumentCreateRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        folderRepository.get(request.folderId());
        var document = new Document(
            request.folderId(),
            request.title(),
            slugify(request.title()),
            request.summary(),
            request.bodyMarkdown(),
            request.sortOrder() == null ? 100 : request.sortOrder(),
            principal.id()
        );
        documentRepository.save(document);
        documentHistoryService.version(document, principal.id(), "Created draft");
        documentHistoryService.status(document.getId(), null, DocumentStatus.DRAFT, "Created draft", principal.id());
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_CREATE, "DOCUMENT", document.getId(), "Document draft created");
        return summary(document);
    }

    public DocumentSummary update(String documentId, DocumentUpdateRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Document document = documentRepository.get(documentId);
        ensureEditable(document);
        document.setTitle(request.title());
        document.setSlug(slugify(request.title()));
        document.setSummary(request.summary());
        document.setBodyMarkdown(request.bodyMarkdown());
        if (request.sortOrder() != null) {
            document.setSortOrder(request.sortOrder());
        }
        document.touch(principal.id());
        documentRepository.save(document);
        documentHistoryService.version(document, principal.id(), request.changeNote());
        searchIndexService.onDocumentChanged(document);
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_UPDATE, "DOCUMENT", documentId, "Document updated");
        return summary(document);
    }

    public DocumentSummary publish(String documentId, DocumentStatusChangeRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Document document = documentRepository.get(documentId);
        if (document.getStatus() == DocumentStatus.DELETED) {
            throw Cms4Exception.badRequest("Deleted documents cannot be published.");
        }
        if (document.getTitle().isBlank() || document.getBodyMarkdown() == null || document.getBodyMarkdown().isBlank()) {
            throw Cms4Exception.badRequest("Title and body are required before publishing.");
        }
        var folder = folderRepository.get(document.getFolderId());
        if (!folder.isPublished()) {
            throw Cms4Exception.badRequest("The containing folder must be published before the document can be published.");
        }
        DocumentStatus from = document.getStatus();
        document.setStatus(DocumentStatus.PUBLISHED);
        document.setPublishedAt(Instant.now());
        document.touch(principal.id());
        documentRepository.save(document);
        documentHistoryService.version(document, principal.id(), "Published document");
        documentHistoryService.status(documentId, from, DocumentStatus.PUBLISHED, request == null ? null : request.reason(), principal.id());
        searchIndexService.onDocumentChanged(document);
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_PUBLISH, "DOCUMENT", documentId, "Document published");
        return summary(document);
    }

    public DocumentSummary unpublish(String documentId, DocumentStatusChangeRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Document document = documentRepository.get(documentId);
        if (document.getStatus() != DocumentStatus.PUBLISHED) {
            throw Cms4Exception.badRequest("Only published documents can be unpublished.");
        }
        document.setStatus(DocumentStatus.UNPUBLISHED);
        document.setUnpublishedAt(Instant.now());
        document.touch(principal.id());
        documentRepository.save(document);
        documentHistoryService.status(documentId, DocumentStatus.PUBLISHED, DocumentStatus.UNPUBLISHED, request == null ? null : request.reason(), principal.id());
        searchIndexService.onDocumentChanged(document);
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_UNPUBLISH, "DOCUMENT", documentId, "Document unpublished");
        return summary(document);
    }

    public void delete(String documentId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Document document = documentRepository.get(documentId);
        DocumentStatus from = document.getStatus();
        document.setStatus(DocumentStatus.DELETED);
        document.setDeletedAt(Instant.now());
        document.touch(principal.id());
        documentRepository.save(document);
        documentHistoryService.status(documentId, from, DocumentStatus.DELETED, "Logical delete", principal.id());
        searchIndexService.onDocumentChanged(document);
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_DELETE, "DOCUMENT", documentId, "Document logically deleted");
    }

    public DocumentSummary move(String documentId, DocumentMoveRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Document document = documentRepository.get(documentId);
        folderRepository.get(request.folderId());
        document.setFolderId(request.folderId());
        document.touch(principal.id());
        documentRepository.save(document);
        searchIndexService.onDocumentChanged(document);
        auditLogService.success(principal.id(), AuditAction.DOCUMENT_UPDATE, "DOCUMENT", documentId, "Document moved");
        return summary(document);
    }

    public List<DocumentSummary> reorder(ReorderRequest request, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        for (var item : request.items()) {
            Document document = documentRepository.get(item.id());
            document.setSortOrder(item.sortOrder());
            document.touch(principal.id());
            documentRepository.save(document);
        }
        return documentRepository.list().stream().map(this::summary).toList();
    }

    public DocumentSummary summary(Document document) {
        var folder = folderRepository.get(document.getFolderId());
        return new DocumentSummary(
            document.getId(),
            document.getFolderId(),
            folder.getPath(),
            document.getTitle(),
            document.getSlug(),
            document.getSummary(),
            document.getStatus(),
            document.getStatus() == DocumentStatus.PUBLISHED,
            !attachmentRepository.listByDocument(document.getId()).isEmpty(),
            document.getSortOrder(),
            document.getCreatedBy(),
            document.getUpdatedAt(),
            document.getPublishedAt()
        );
    }

    private DocumentDetail detail(Document document) {
        var folder = folderRepository.get(document.getFolderId());
        var rendered = markdownRenderingService.render(document.getBodyMarkdown());
        return new DocumentDetail(
            document.getId(),
            document.getFolderId(),
            folder.getPath(),
            document.getTitle(),
            document.getSlug(),
            document.getSummary(),
            document.getBodyMarkdown(),
            rendered.html(),
            rendered.toc(),
            document.getStatus(),
            document.getCreatedBy(),
            document.getCreatedAt(),
            document.getUpdatedAt(),
            document.getPublishedAt(),
            attachmentRepository.listByDocument(document.getId()).stream()
                .map(attachment -> new com.company.cms4.dto.DocumentDtos.AttachmentSummary(
                    attachment.getId(),
                    attachment.getDocumentId(),
                    attachment.getOriginalFilename(),
                    attachment.getMimeType(),
                    attachment.getFileSizeBytes(),
                    attachment.getUploadedAt(),
                    attachment.getUploadedBy()
                ))
                .toList()
        );
    }

    private void ensureEditable(Document document) {
        if (document.getStatus() == DocumentStatus.DELETED) {
            throw Cms4Exception.badRequest("Deleted documents cannot be edited.");
        }
    }

    private String slugify(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9가-힣]+", "-").replaceAll("^-|-$", "");
    }
}
