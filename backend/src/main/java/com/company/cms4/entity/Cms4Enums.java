package com.company.cms4.entity;

public final class Cms4Enums {
    private Cms4Enums() {
    }

    public enum RoleCode {
        USER,
        CONTENT_MANAGER,
        OPERATOR,
        SUPER_ADMIN
    }

    public enum DocumentStatus {
        DRAFT,
        PUBLISHED,
        UNPUBLISHED,
        DELETED
    }

    public enum AuditAction {
        FOLDER_CREATE,
        FOLDER_UPDATE,
        FOLDER_MOVE,
        FOLDER_DELETE,
        DOCUMENT_CREATE,
        DOCUMENT_UPDATE,
        DOCUMENT_PUBLISH,
        DOCUMENT_UNPUBLISH,
        DOCUMENT_DELETE,
        ATTACHMENT_UPLOAD,
        ATTACHMENT_DOWNLOAD,
        ATTACHMENT_DELETE,
        PDF_IMPORT,
        SETTING_UPDATE,
        BACKUP_CREATE,
        BACKUP_RESTORE
    }

    public enum JobStatus {
        PENDING,
        RUNNING,
        SUCCEEDED,
        FAILED,
        CANCELLED
    }
}
