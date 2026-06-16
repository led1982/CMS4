package com.company.cms4.service;

import com.company.cms4.config.FilePolicyProperties;
import com.company.cms4.dto.DocumentDtos.AttachmentSummary;
import com.company.cms4.entity.Cms4Enums.AuditAction;
import com.company.cms4.entity.Cms4Enums.RoleCode;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import com.company.cms4.repository.AttachmentRepository;
import com.company.cms4.repository.AttachmentRepository.Attachment;
import com.company.cms4.repository.DocumentRepository;
import com.company.cms4.security.CmsPrincipal;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttachmentService {
    private final AttachmentRepository attachmentRepository;
    private final DocumentRepository documentRepository;
    private final FileStorageService fileStorageService;
    private final FilePolicyProperties filePolicyProperties;
    private final AuditLogService auditLogService;

    public AttachmentService(
        AttachmentRepository attachmentRepository,
        DocumentRepository documentRepository,
        FileStorageService fileStorageService,
        FilePolicyProperties filePolicyProperties,
        AuditLogService auditLogService
    ) {
        this.attachmentRepository = attachmentRepository;
        this.documentRepository = documentRepository;
        this.fileStorageService = fileStorageService;
        this.filePolicyProperties = filePolicyProperties;
        this.auditLogService = auditLogService;
    }

    public List<AttachmentSummary> list(String documentId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        documentRepository.get(documentId);
        return attachmentRepository.listByDocument(documentId).stream().map(this::summary).toList();
    }

    public List<AttachmentSummary> listAll(CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.OPERATOR, RoleCode.SUPER_ADMIN);
        return attachmentRepository.list().stream().map(this::summary).toList();
    }

    public AttachmentSummary upload(String documentId, MultipartFile file, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        documentRepository.get(documentId);
        validate(file);
        try {
            var original = file.getOriginalFilename() == null || file.getOriginalFilename().isBlank() ? "attachment.bin" : file.getOriginalFilename();
            var stored = fileStorageService.store(original, contentType(file), file.getBytes());
            var attachment = new Attachment(
                documentId,
                original,
                safeFilename(original),
                contentType(file),
                file.getSize(),
                stored.id(),
                stored.checksum(),
                principal.id()
            );
            attachmentRepository.save(attachment);
            auditLogService.success(principal.id(), AuditAction.ATTACHMENT_UPLOAD, "ATTACHMENT", attachment.getId(), "Attachment uploaded");
            return summary(attachment);
        } catch (IOException ex) {
            throw Cms4Exception.unprocessable("Attachment could not be stored.");
        }
    }

    public void delete(String attachmentId, CmsPrincipal principal) {
        principal.requireAny(RoleCode.CONTENT_MANAGER, RoleCode.SUPER_ADMIN);
        Attachment attachment = attachmentRepository.get(attachmentId);
        attachment.setDeleted(true);
        attachment.touch(principal.id());
        attachmentRepository.save(attachment);
        auditLogService.success(principal.id(), AuditAction.ATTACHMENT_DELETE, "ATTACHMENT", attachmentId, "Attachment deleted");
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw Cms4Exception.badRequest("A file is required.");
        }
        if (file.getSize() > filePolicyProperties.getMaxSingleFileBytes()) {
            throw Cms4Exception.payloadTooLarge("Single files are limited to 10MB and each request is limited to 20MB.");
        }
        if (!filePolicyProperties.getAllowedMimeTypes().contains(contentType(file))) {
            throw Cms4Exception.unsupportedMediaType("This file type is not allowed.");
        }
    }

    private String contentType(MultipartFile file) {
        return file.getContentType() == null || file.getContentType().isBlank() ? "application/octet-stream" : file.getContentType();
    }

    private String safeFilename(String filename) {
        String cleaned = filename.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9가-힣._-]+", "-").replaceAll("^-|-$", "");
        return cleaned.isBlank() ? "attachment.bin" : cleaned;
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
}
