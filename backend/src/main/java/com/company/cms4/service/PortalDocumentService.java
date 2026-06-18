package com.company.cms4.service;

import com.company.cms4.dto.DocumentDtos.AttachmentSummary;
import com.company.cms4.dto.DocumentDtos.DocumentDetail;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.AttachmentRepository.Attachment;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.repository.DocumentRepository.Document;
import com.company.cms4.repository.FolderRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PortalDocumentService {
    private final DocumentRepository documentRepository;
    private final FolderRepository folderRepository;
    private final AttachmentRepository attachmentRepository;
    private final PortalFolderService portalFolderService;
    private final MarkdownRenderingService markdownRenderingService;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    public PortalDocumentService(
        DocumentRepository documentRepository,
        FolderRepository folderRepository,
        AttachmentRepository attachmentRepository,
        PortalFolderService portalFolderService,
        MarkdownRenderingService markdownRenderingService,
        FileStorageService fileStorageService,
        AuditLogService auditLogService
    ) {
        this.documentRepository = documentRepository;
        this.folderRepository = folderRepository;
        this.attachmentRepository = attachmentRepository;
        this.portalFolderService = portalFolderService;
        this.markdownRenderingService = markdownRenderingService;
        this.fileStorageService = fileStorageService;
        this.auditLogService = auditLogService;
    }

    public DocumentDetail detail(String documentId) {
        Document document = publishedDocument(documentId);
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
            attachmentRepository.listByDocument(documentId).stream().map(this::summary).toList()
        );
    }

    public DownloadPayload download(String attachmentId) {
        Attachment attachment = attachmentRepository.get(attachmentId);
        publishedDocument(attachment.getDocumentId());
        auditLogService.success("portal-user", AuditAction.ATTACHMENT_DOWNLOAD, "ATTACHMENT", attachmentId, "Portal attachment download");
        var stored = fileStorageService.get(attachment.getFileStorageObjectId());
        return new DownloadPayload(attachment.getSafeFilename(), attachment.getMimeType(), stored.bytes());
    }

    public Document publishedDocument(String documentId) {
        Document document = documentRepository.get(documentId);
        if (document.getStatus() != DocumentStatus.PUBLISHED || !portalFolderService.isFolderVisible(document.getFolderId())) {
            throw Cms4Exception.notFound("Document was not found.");
        }
        return document;
    }

    private AttachmentSummary summary(Attachment attachment) {
        return new AttachmentSummary(
            attachment.getId(),
            attachment.getDocumentId(),
            attachment.getOriginalFilename(),
            attachment.getMimeType(),
            attachment.getFileSizeBytes(),
            attachment.getUploadedAt(),
            attachment.getUploadedBy()
        );
    }

    public record DownloadPayload(String filename, String mimeType, byte[] bytes) {
    }
}
