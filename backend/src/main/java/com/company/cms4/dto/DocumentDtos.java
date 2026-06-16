package com.company.cms4.dto;

import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.entity.Cms4Enums.JobStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class DocumentDtos {
    private DocumentDtos() {
    }

    public record TocItem(String id, String title, int level) {
    }

    public record AttachmentSummary(
        String id,
        String documentId,
        String originalFilename,
        String mimeType,
        long fileSizeBytes,
        Instant uploadedAt,
        String uploadedBy
    ) {
    }

    public record DocumentSummary(
        String id,
        String folderId,
        String folderPath,
        String title,
        String slug,
        String summary,
        DocumentStatus status,
        boolean published,
        boolean hasAttachments,
        int sortOrder,
        String author,
        Instant updatedAt,
        Instant publishedAt
    ) {
    }

    public record DocumentDetail(
        String id,
        String folderId,
        String folderPath,
        String title,
        String slug,
        String summary,
        String bodyMarkdown,
        String bodyHtml,
        List<TocItem> tableOfContents,
        DocumentStatus status,
        String author,
        Instant createdAt,
        Instant updatedAt,
        Instant publishedAt,
        List<AttachmentSummary> attachments
    ) {
    }

    public record DocumentCreateRequest(
        @NotBlank String folderId,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 500) String summary,
        @NotBlank String bodyMarkdown,
        Integer sortOrder
    ) {
    }

    public record DocumentUpdateRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 500) String summary,
        @NotBlank String bodyMarkdown,
        Integer sortOrder,
        @Size(max = 500) String changeNote
    ) {
    }

    public record DocumentMoveRequest(@NotBlank String folderId) {
    }

    public record DocumentStatusChangeRequest(@Size(max = 500) String reason) {
    }

    public record SortItem(@NotBlank String id, int sortOrder) {
    }

    public record ReorderRequest(List<SortItem> items) {
    }

    public record PdfImportJob(
        String id,
        String filename,
        JobStatus status,
        String documentId,
        String message,
        Instant createdAt,
        Instant finishedAt
    ) {
    }

    public record SystemHealthResponse(
        String api,
        String database,
        String fileStorage,
        String searchIndex,
        String recentErrors,
        Instant checkedAt
    ) {
    }

    public record SystemSettingResponse(String key, String value, boolean secret, Instant updatedAt, String updatedBy) {
    }

    public record SystemSettingUpdateRequest(@NotBlank String value, boolean secret) {
    }

    public record BackupHistoryResponse(
        String id,
        String type,
        String status,
        String storageReference,
        String details,
        Instant startedAt,
        Instant finishedAt
    ) {
    }

    public record BackupRequest(@NotBlank String type) {
    }
}
