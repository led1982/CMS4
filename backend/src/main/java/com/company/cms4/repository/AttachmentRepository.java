package com.company.cms4.repository;

import com.company.cms4.entity.AuditableEntity;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class AttachmentRepository {
    public static final String ATTACHMENT_SECURITY = "attachment-security-awareness";
    public static final String STORAGE_SECURITY = "storage-security-awareness";

    private final DocumentRepository documentRepository;
    private final Map<String, Attachment> attachments = new ConcurrentHashMap<>();

    public AttachmentRepository(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @PostConstruct
    void seed() {
        save(new Attachment(
            ATTACHMENT_SECURITY,
            DocumentRepository.DOC_SECURITY,
            "security-awareness.pdf",
            "security-awareness.pdf",
            "application/pdf",
            524_288,
            STORAGE_SECURITY,
            "seed-checksum",
            "content-manager"
        ));
    }

    public Attachment save(Attachment attachment) {
        attachments.put(attachment.getId(), attachment);
        try {
            var document = documentRepository.get(attachment.getDocumentId());
            document.setHasAttachments(listByDocument(attachment.getDocumentId()).stream().anyMatch(item -> !item.isDeleted()));
            documentRepository.save(document);
        } catch (Cms4Exception ignored) {
            // Attachment metadata may be retained during document deletion; callers validate visibility.
        }
        return attachment;
    }

    public Attachment get(String id) {
        var attachment = attachments.get(id);
        if (attachment == null || attachment.isDeleted()) {
            throw Cms4Exception.notFound("Attachment was not found.");
        }
        return attachment;
    }

    public List<Attachment> listByDocument(String documentId) {
        return attachments.values().stream()
            .filter(attachment -> documentId.equals(attachment.getDocumentId()))
            .filter(attachment -> !attachment.isDeleted())
            .sorted(Comparator.comparing(Attachment::getUploadedAt))
            .toList();
    }

    public List<Attachment> list() {
        return attachments.values().stream()
            .filter(attachment -> !attachment.isDeleted())
            .sorted(Comparator.comparing(Attachment::getUploadedAt).reversed())
            .toList();
    }

    public static class Attachment extends AuditableEntity {
        private final String documentId;
        private final String originalFilename;
        private final String safeFilename;
        private final String mimeType;
        private final long fileSizeBytes;
        private final String fileStorageObjectId;
        private final String checksum;
        private final Instant uploadedAt;
        private final String uploadedBy;
        private boolean deleted;

        public Attachment(
            String documentId,
            String originalFilename,
            String safeFilename,
            String mimeType,
            long fileSizeBytes,
            String fileStorageObjectId,
            String checksum,
            String actor
        ) {
            super(actor);
            this.documentId = documentId;
            this.originalFilename = originalFilename;
            this.safeFilename = safeFilename;
            this.mimeType = mimeType;
            this.fileSizeBytes = fileSizeBytes;
            this.fileStorageObjectId = fileStorageObjectId;
            this.checksum = checksum;
            this.uploadedAt = Instant.now();
            this.uploadedBy = actor;
        }

        public Attachment(
            String id,
            String documentId,
            String originalFilename,
            String safeFilename,
            String mimeType,
            long fileSizeBytes,
            String fileStorageObjectId,
            String checksum,
            String actor
        ) {
            super(id, Instant.now(), actor, Instant.now(), actor);
            this.documentId = documentId;
            this.originalFilename = originalFilename;
            this.safeFilename = safeFilename;
            this.mimeType = mimeType;
            this.fileSizeBytes = fileSizeBytes;
            this.fileStorageObjectId = fileStorageObjectId;
            this.checksum = checksum;
            this.uploadedAt = Instant.now();
            this.uploadedBy = actor;
        }

        public String getDocumentId() {
            return documentId;
        }

        public String getOriginalFilename() {
            return originalFilename;
        }

        public String getSafeFilename() {
            return safeFilename;
        }

        public String getMimeType() {
            return mimeType;
        }

        public long getFileSizeBytes() {
            return fileSizeBytes;
        }

        public String getFileStorageObjectId() {
            return fileStorageObjectId;
        }

        public String getChecksum() {
            return checksum;
        }

        public Instant getUploadedAt() {
            return uploadedAt;
        }

        public String getUploadedBy() {
            return uploadedBy;
        }

        public boolean isDeleted() {
            return deleted;
        }

        public void setDeleted(boolean deleted) {
            this.deleted = deleted;
        }
    }
}
