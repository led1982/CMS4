package com.company.cms4.repository;

import com.company.cms4.entity.AuditableEntity;
import com.company.cms4.entity.Cms4Enums.DocumentStatus;
import com.company.cms4.exception.GlobalExceptionHandler.Cms4Exception;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class DocumentRepository {
    public static final String DOC_SECURITY = "doc-security-awareness";
    public static final String DOC_DEPLOY = "doc-deploy-runbook";
    public static final String DOC_BACKUP = "doc-backup-guide";
    public static final String DOC_DRAFT = "doc-private-draft";

    private final Map<String, Document> documents = new ConcurrentHashMap<>();
    private final Map<String, List<DocumentVersion>> versions = new ConcurrentHashMap<>();
    private final Map<String, List<DocumentStatusHistory>> histories = new ConcurrentHashMap<>();

    @PostConstruct
    void seed() {
        var now = Instant.now();
        var security = new Document(
            DOC_SECURITY,
            FolderRepository.FOLDER_HR,
            "보안 정책 업데이트",
            "security-policy-update",
            "연례 보안 정책과 피싱 대응 지침입니다.",
            """
            # 보안 정책 업데이트

            임직원은 승인된 저장소와 강한 비밀번호를 사용해야 합니다.

            ## 주요 변경

            | 항목 | 정책 |
            | --- | --- |
            | MFA | 필수 |
            | 외부 공유 | 승인 필요 |

            ```text
            report suspicious email to security@example.com
            ```
            """,
            DocumentStatus.PUBLISHED,
            10,
            "content-manager",
            now.minus(2, ChronoUnit.DAYS)
        );
        security.setPublishedAt(now.minus(1, ChronoUnit.DAYS));
        save(security);
        appendVersion(security, "seed", "Initial published version");
        appendHistory(DOC_SECURITY, null, DocumentStatus.PUBLISHED, "Seed published document", "seed");

        var deploy = new Document(
            DOC_DEPLOY,
            FolderRepository.FOLDER_DEPLOY,
            "배포 절차",
            "deploy-runbook",
            "서비스 배포 전후 점검 절차입니다.",
            "# 배포 절차\n\n1. 변경 사항을 확인합니다.\n2. 이미지를 재빌드합니다.\n3. 헬스 체크를 확인합니다.",
            DocumentStatus.PUBLISHED,
            20,
            "content-manager",
            now.minus(3, ChronoUnit.DAYS)
        );
        deploy.setPublishedAt(now.minus(2, ChronoUnit.DAYS));
        save(deploy);
        appendVersion(deploy, "seed", "Initial published version");
        appendHistory(DOC_DEPLOY, null, DocumentStatus.PUBLISHED, "Seed published document", "seed");

        var backup = new Document(
            DOC_BACKUP,
            FolderRepository.FOLDER_OPS,
            "백업 요청 방법",
            "backup-request-guide",
            "DB와 업로드 파일 백업 요청 절차입니다.",
            "# 백업 요청 방법\n\n운영자는 백업 이력을 확인하고 복구 검증 체크리스트를 완료합니다.",
            DocumentStatus.PUBLISHED,
            30,
            "operator",
            now.minus(4, ChronoUnit.DAYS)
        );
        backup.setPublishedAt(now.minus(3, ChronoUnit.DAYS));
        save(backup);
        appendVersion(backup, "seed", "Initial published version");
        appendHistory(DOC_BACKUP, null, DocumentStatus.PUBLISHED, "Seed published document", "seed");

        var draft = new Document(
            DOC_DRAFT,
            FolderRepository.FOLDER_PRIVATE,
            "비공개 마이그레이션 초안",
            "private-migration-draft",
            "포털에 노출되면 안 되는 초안입니다.",
            "# 비공개 초안\n\n이 문서는 아직 게시되지 않았습니다.",
            DocumentStatus.DRAFT,
            10,
            "content-manager",
            now.minus(1, ChronoUnit.HOURS)
        );
        save(draft);
        appendVersion(draft, "seed", "Initial draft");
        appendHistory(DOC_DRAFT, null, DocumentStatus.DRAFT, "Seed draft document", "seed");
    }

    public Document save(Document document) {
        document.setBodyPlainText(toPlainText(document.getBodyMarkdown()));
        documents.put(document.getId(), document);
        return document;
    }

    public Document get(String id) {
        var document = documents.get(id);
        if (document == null || document.getStatus() == DocumentStatus.DELETED) {
            throw Cms4Exception.notFound("Document was not found.");
        }
        return document;
    }

    public List<Document> list() {
        return documents.values().stream()
            .filter(document -> document.getStatus() != DocumentStatus.DELETED)
            .sorted(Comparator.comparing(Document::getUpdatedAt).reversed())
            .toList();
    }

    public List<Document> listByFolder(String folderId) {
        return documents.values().stream()
            .filter(document -> document.getStatus() != DocumentStatus.DELETED)
            .filter(document -> folderId.equals(document.getFolderId()))
            .sorted(Comparator.comparing(Document::getSortOrder).thenComparing(Document::getTitle))
            .toList();
    }

    public List<Document> listPublishedByFolder(String folderId) {
        return listByFolder(folderId).stream()
            .filter(document -> document.getStatus() == DocumentStatus.PUBLISHED)
            .toList();
    }

    public DocumentVersion appendVersion(Document document, String actor, String changeNote) {
        var next = versions.getOrDefault(document.getId(), List.of()).size() + 1;
        var version = new DocumentVersion(
            "version-" + document.getId() + "-" + next,
            document.getId(),
            next,
            document.getTitle(),
            document.getSummary(),
            document.getBodyMarkdown(),
            document.getBodyPlainText(),
            changeNote,
            Instant.now(),
            actor
        );
        versions.compute(document.getId(), (id, current) -> {
            var updated = new java.util.ArrayList<DocumentVersion>(current == null ? List.of() : current);
            updated.add(version);
            return List.copyOf(updated);
        });
        document.setCurrentVersionId(version.id());
        return version;
    }

    public DocumentStatusHistory appendHistory(String documentId, DocumentStatus from, DocumentStatus to, String reason, String actor) {
        var history = new DocumentStatusHistory(documentId, from, to, reason, Instant.now(), actor);
        histories.compute(documentId, (id, current) -> {
            var updated = new java.util.ArrayList<DocumentStatusHistory>(current == null ? List.of() : current);
            updated.add(history);
            return List.copyOf(updated);
        });
        return history;
    }

    public List<DocumentStatusHistory> histories(String documentId) {
        return histories.getOrDefault(documentId, List.of());
    }

    private static String toPlainText(String markdown) {
        if (markdown == null) {
            return "";
        }
        return markdown
            .replaceAll("(?m)^#{1,6}\\s*", "")
            .replaceAll("```[\\s\\S]*?```", " ")
            .replaceAll("[*_`>|#\\[\\]()]"," ")
            .replaceAll("\\s+", " ")
            .trim();
    }

    public static class Document extends AuditableEntity {
        private String folderId;
        private String title;
        private String slug;
        private String summary;
        private String bodyMarkdown;
        private String bodyPlainText;
        private DocumentStatus status;
        private String currentVersionId;
        private Instant publishedAt;
        private Instant unpublishedAt;
        private Instant deletedAt;
        private int sortOrder;
        private boolean hasAttachments;

        public Document(String folderId, String title, String slug, String summary, String bodyMarkdown, int sortOrder, String actor) {
            super(actor);
            this.folderId = folderId;
            this.title = title;
            this.slug = slug;
            this.summary = summary;
            this.bodyMarkdown = bodyMarkdown;
            this.status = DocumentStatus.DRAFT;
            this.sortOrder = sortOrder;
        }

        public Document(
            String id,
            String folderId,
            String title,
            String slug,
            String summary,
            String bodyMarkdown,
            DocumentStatus status,
            int sortOrder,
            String actor,
            Instant updatedAt
        ) {
            super(id, updatedAt, actor, updatedAt, actor);
            this.folderId = folderId;
            this.title = title;
            this.slug = slug;
            this.summary = summary;
            this.bodyMarkdown = bodyMarkdown;
            this.status = status;
            this.sortOrder = sortOrder;
        }

        public String getFolderId() {
            return folderId;
        }

        public void setFolderId(String folderId) {
            this.folderId = folderId;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSlug() {
            return slug;
        }

        public void setSlug(String slug) {
            this.slug = slug;
        }

        public String getSummary() {
            return summary;
        }

        public void setSummary(String summary) {
            this.summary = summary;
        }

        public String getBodyMarkdown() {
            return bodyMarkdown;
        }

        public void setBodyMarkdown(String bodyMarkdown) {
            this.bodyMarkdown = bodyMarkdown;
        }

        public String getBodyPlainText() {
            return bodyPlainText;
        }

        public void setBodyPlainText(String bodyPlainText) {
            this.bodyPlainText = bodyPlainText;
        }

        public DocumentStatus getStatus() {
            return status;
        }

        public void setStatus(DocumentStatus status) {
            this.status = status;
        }

        public String getCurrentVersionId() {
            return currentVersionId;
        }

        public void setCurrentVersionId(String currentVersionId) {
            this.currentVersionId = currentVersionId;
        }

        public Instant getPublishedAt() {
            return publishedAt;
        }

        public void setPublishedAt(Instant publishedAt) {
            this.publishedAt = publishedAt;
        }

        public Instant getUnpublishedAt() {
            return unpublishedAt;
        }

        public void setUnpublishedAt(Instant unpublishedAt) {
            this.unpublishedAt = unpublishedAt;
        }

        public Instant getDeletedAt() {
            return deletedAt;
        }

        public void setDeletedAt(Instant deletedAt) {
            this.deletedAt = deletedAt;
        }

        public int getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(int sortOrder) {
            this.sortOrder = sortOrder;
        }

        public boolean isHasAttachments() {
            return hasAttachments;
        }

        public void setHasAttachments(boolean hasAttachments) {
            this.hasAttachments = hasAttachments;
        }
    }

    public record DocumentVersion(
        String id,
        String documentId,
        int versionNumber,
        String title,
        String summary,
        String bodyMarkdown,
        String bodyPlainText,
        String changeNote,
        Instant createdAt,
        String createdBy
    ) {
    }

    public record DocumentStatusHistory(
        String documentId,
        DocumentStatus fromStatus,
        DocumentStatus toStatus,
        String reason,
        Instant changedAt,
        String changedBy
    ) {
    }
}
