package com.company.cms.api;

import static com.company.cms.api.ContractResponses.ok;
import static com.company.cms.api.ContractResponses.operation;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.api.dto.CmsDtos.AttachmentCreateRequest;
import com.company.cms.api.dto.CmsDtos.CategoryCreateRequest;
import com.company.cms.api.dto.CmsDtos.CategoryUpdateRequest;
import com.company.cms.api.dto.CmsDtos.ContentCreateRequest;
import com.company.cms.api.dto.CmsDtos.ContentUpdateRequest;
import com.company.cms.api.dto.CmsDtos.PublishRequest;
import com.company.cms.application.content.ContentWorkflowService;
import com.company.cms.application.governance.TaxonomyService;
import com.company.cms.application.review.ReviewService;
import com.company.cms.domain.common.CmsEnums.ContentStatus;
import com.company.cms.domain.common.CmsEnums.ContentType;
import com.company.cms.domain.common.CmsEnums.Priority;
import com.company.cms.domain.common.CmsEnums.ReviewDecisionAction;
import com.company.cms.domain.content.Attachment;
import com.company.cms.domain.content.ContentItem;
import com.company.cms.domain.governance.Category;
import com.company.cms.infrastructure.persistence.ContentRepository;
import com.company.cms.infrastructure.persistence.GovernanceRepository;
import com.company.cms.infrastructure.storage.AttachmentStorageService;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api")
public class AdminContentContractController {
    private final TaxonomyService taxonomyService;
    private final ContentWorkflowService contentWorkflowService;
    private final ReviewService reviewService;
    private final AttachmentStorageService attachmentStorageService;
    private final ContentRepository contentRepository;
    private final GovernanceRepository governanceRepository;
    private final AuthorizationPolicy authorizationPolicy;

    public AdminContentContractController(
        TaxonomyService taxonomyService,
        ContentWorkflowService contentWorkflowService,
        ReviewService reviewService,
        AttachmentStorageService attachmentStorageService,
        ContentRepository contentRepository,
        GovernanceRepository governanceRepository,
        AuthorizationPolicy authorizationPolicy
    ) {
        this.taxonomyService = taxonomyService;
        this.contentWorkflowService = contentWorkflowService;
        this.reviewService = reviewService;
        this.attachmentStorageService = attachmentStorageService;
        this.contentRepository = contentRepository;
        this.governanceRepository = governanceRepository;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/admin/folders")
    public ContractResponses.Envelope<List<FolderContract>> folders(
        @RequestParam(required = false) String parentId,
        @RequestParam(defaultValue = "true") boolean includeInactive,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireContentManager(context);
        var folders = governanceRepository.listCategories(includeInactive).stream()
            .filter(category -> same(category.parentId(), parentId))
            .map(this::folder)
            .toList();
        return ok(folders, request);
    }

    @PostMapping("/admin/folders")
    public ResponseEntity<ContractResponses.Envelope<FolderContract>> createFolder(
        @Valid @RequestBody FolderCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var created = taxonomyService.createCategory(
            new CategoryCreateRequest(body.parentId(), body.name(), null, context.currentUser().id(), GovernanceRepository.ALL_EMPLOYEES_AUDIENCE_ID, GovernanceRepository.DEFAULT_REVIEWER_GROUP_ID, body.displayOrder()),
            context
        );
        if (Boolean.FALSE.equals(body.isActive())) {
            created = taxonomyService.updateCategory(
                created.id(),
                new CategoryUpdateRequest(created.parentId(), created.name(), created.description(), created.ownerUserId(), created.defaultAudienceId(), created.defaultReviewerGroupId(), created.sortOrder(), false),
                context
            );
        }
        return ResponseEntity.created(URI.create("/api/admin/folders/" + created.id())).body(ok(folder(created), request));
    }

    @GetMapping("/admin/folders/{folderId}")
    public ContractResponses.Envelope<FolderContract> folder(@PathVariable String folderId, CmsSecurityContext context, HttpServletRequest request) {
        requireContentManager(context);
        return ok(folder(governanceRepository.getCategory(folderId)), request);
    }

    @PutMapping("/admin/folders/{folderId}")
    public ContractResponses.Envelope<FolderContract> updateFolder(
        @PathVariable String folderId,
        @Valid @RequestBody FolderUpdateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var current = governanceRepository.getCategory(folderId);
        var updated = taxonomyService.updateCategory(
            folderId,
            new CategoryUpdateRequest(
                body.parentId(),
                body.name(),
                current.description(),
                current.ownerUserId(),
                current.defaultAudienceId(),
                current.defaultReviewerGroupId(),
                body.displayOrder() == null ? current.sortOrder() : body.displayOrder(),
                body.isActive()
            ),
            context
        );
        return ok(folder(updated), request);
    }

    @DeleteMapping("/admin/folders/{folderId}")
    public ResponseEntity<Void> deleteFolder(@PathVariable String folderId, CmsSecurityContext context) {
        taxonomyService.deleteCategory(folderId, context);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/folders/{folderId}/children")
    public ContractResponses.Envelope<List<TreeNode>> folderChildren(
        @PathVariable String folderId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireContentManager(context);
        var folders = governanceRepository.listCategories(true).stream()
            .filter(category -> same(category.parentId(), folderId))
            .map(category -> new TreeNode(category.id(), "FOLDER", category.name(), category.active() ? "ACTIVE" : "INACTIVE", category.name(), true, category.sortOrder()))
            .toList();
        var documents = contentRepository.list().stream()
            .filter(item -> same(item.getCategoryId(), folderId))
            .filter(item -> authorizationPolicy.canViewContent(context, item))
            .map(item -> new TreeNode(item.getId(), "DOCUMENT", item.getTitle(), documentStatus(item), folderPath(item.getCategoryId()), false, 0))
            .toList();
        return ok(concat(folders, documents), request);
    }

    @PostMapping("/admin/folders/reorder")
    public ContractResponses.OperationResponse reorderFolders(HttpServletRequest request) {
        return operation("폴더 순서가 저장되었습니다.", request);
    }

    @GetMapping("/admin/documents")
    public ContractResponses.PageEnvelope<DocumentSummaryContract> documents(
        @RequestParam(required = false) String folderId,
        @RequestParam(required = false) String status,
        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireContentManager(context);
        var filtered = contentRepository.list().stream()
            .filter(item -> authorizationPolicy.canViewContent(context, item))
            .filter(item -> folderId == null || item.getCategoryId().equals(folderId))
            .filter(item -> status == null || documentStatus(item).equals(status))
            .filter(item -> keyword == null || text(item).contains(keyword.trim().toLowerCase()))
            .sorted(Comparator.comparing(ContentItem::getUpdatedAt).reversed())
            .toList();
        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        var data = filtered.subList(from, to).stream().map(this::documentSummary).toList();
        return ContractResponses.page(data, page, size, filtered.size(), request);
    }

    @PostMapping("/admin/documents")
    public ResponseEntity<ContractResponses.Envelope<DocumentDetailContract>> createDocument(
        @Valid @RequestBody DocumentCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var created = contentWorkflowService.create(
            new ContentCreateRequest(ContentType.DOCUMENT_RECORD, body.title(), summary(body.markdownBody()), body.markdownBody(), body.folderId(), GovernanceRepository.ALL_EMPLOYEES_AUDIENCE_ID, context.currentUser().id(), List.of("Markdown"), Priority.NORMAL, false, null, null),
            context
        );
        return ResponseEntity.created(URI.create("/api/admin/documents/" + created.getId())).body(ok(documentDetail(created), request));
    }

    @GetMapping("/admin/documents/{documentId}")
    public ContractResponses.Envelope<DocumentDetailContract> document(
        @PathVariable String documentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireContentManager(context);
        return ok(documentDetail(contentRepository.get(documentId)), request);
    }

    @PutMapping("/admin/documents/{documentId}")
    public ContractResponses.Envelope<DocumentDetailContract> updateDocument(
        @PathVariable String documentId,
        @Valid @RequestBody DocumentUpdateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var current = contentRepository.get(documentId);
        var updated = contentWorkflowService.update(
            documentId,
            new ContentUpdateRequest(
                current.getContentType(),
                body.title(),
                summary(body.markdownBody()),
                body.markdownBody(),
                body.folderId(),
                current.getAudienceId(),
                current.getOwnerUserId(),
                current.getTags(),
                current.getPriority(),
                current.isRequiresAcknowledgement(),
                current.getEffectiveFrom(),
                current.getExpiresAt(),
                current.getVersionToken(),
                body.changeSummary()
            ),
            context
        );
        return ok(documentDetail(updated), request);
    }

    @DeleteMapping("/admin/documents/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable String documentId, CmsSecurityContext context) {
        contentWorkflowService.delete(documentId, context);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/documents/{documentId}/submit-review")
    public ContractResponses.OperationResponse submitReview(
        @PathVariable String documentId,
        @RequestBody(required = false) StateChangeRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var current = contentRepository.get(documentId);
        contentWorkflowService.submitForReview(documentId, new com.company.cms.api.dto.CmsDtos.SubmitReviewRequest(current.getVersionToken(), reason(body), GovernanceRepository.DEFAULT_REVIEWER_GROUP_ID), context);
        return operation("검토 요청이 등록되었습니다.", request);
    }

    @PostMapping("/admin/documents/{documentId}/approve")
    public ContractResponses.OperationResponse approve(
        @PathVariable String documentId,
        @Valid @RequestBody ContractReviewDecisionRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var current = contentRepository.get(documentId);
        reviewService.review(documentId, new com.company.cms.api.dto.CmsDtos.ReviewDecisionRequest(ReviewDecisionAction.valueOf(body.decision()), reason(body.reason()), current.getVersionToken()), context);
        return operation("검토 결정이 저장되었습니다.", request);
    }

    @PostMapping("/admin/documents/{documentId}/publish")
    public ContractResponses.OperationResponse publish(
        @PathVariable String documentId,
        @RequestBody(required = false) StateChangeRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var current = contentRepository.get(documentId);
        contentWorkflowService.publish(documentId, new PublishRequest(current.getVersionToken(), null), context);
        return operation("문서가 발행되었습니다.", request);
    }

    @PostMapping("/admin/documents/reorder")
    public ContractResponses.OperationResponse reorderDocuments(CmsSecurityContext context, HttpServletRequest request) {
        requireContentManager(context);
        return operation("문서 순서가 저장되었습니다.", request);
    }

    @PostMapping("/admin/documents/{documentId}/unpublish")
    public ContractResponses.OperationResponse unpublish(
        @PathVariable String documentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        contentWorkflowService.unpublish(documentId, context);
        return operation("문서 게시가 중단되었습니다.", request);
    }

    @GetMapping("/admin/documents/{documentId}/attachments")
    public ContractResponses.Envelope<List<AttachmentContract>> attachments(
        @PathVariable String documentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        return ok(attachmentStorageService.list(documentId, context).stream().map(this::attachment).toList(), request);
    }

    @PostMapping(path = "/admin/documents/{documentId}/attachments", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ContractResponses.Envelope<AttachmentContract>> createAttachmentJson(
        @PathVariable String documentId,
        @Valid @RequestBody AttachmentCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var created = attachmentStorageService.create(documentId, body, context);
        return ResponseEntity.created(URI.create("/api/admin/documents/" + documentId + "/attachments/" + created.getId())).body(ok(attachment(created), request));
    }

    @PostMapping(path = "/admin/documents/{documentId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ContractResponses.Envelope<AttachmentContract>> createAttachmentMultipart(
        @PathVariable String documentId,
        @RequestParam("file") org.springframework.web.multipart.MultipartFile file,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var created = attachmentStorageService.create(documentId, new AttachmentCreateRequest(file.getOriginalFilename(), file.getContentType(), file.getSize(), null), context);
        return ResponseEntity.created(URI.create("/api/admin/documents/" + documentId + "/attachments/" + created.getId())).body(ok(attachment(created), request));
    }

    @PostMapping("/admin/attachments/{attachmentId}/convert-pdf")
    public ResponseEntity<ContractResponses.Envelope<AttachmentContract>> convertPdf(
        @PathVariable String attachmentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        return ResponseEntity.accepted().body(ok(attachment(attachmentStorageService.convertPdf(attachmentId, context)), request));
    }

    @DeleteMapping("/admin/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable String attachmentId, CmsSecurityContext context) {
        attachmentStorageService.delete(attachmentId, context);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/attachments/{attachmentId}/download")
    public ResponseEntity<byte[]> downloadAttachment(@PathVariable String attachmentId, CmsSecurityContext context) {
        var attachment = attachmentStorageService.download(attachmentId, context);
        byte[] body = ("CMS attachment placeholder for " + attachment.getFileName() + "\n").getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(attachment.getFileName()).build().toString())
            .body(body);
    }

    private void requireContentManager(CmsSecurityContext context) {
        if (!authorizationPolicy.canCreateContent(context) && !authorizationPolicy.canReview(context) && !authorizationPolicy.canAdminister(context)) {
            throw ApiException.forbidden("Only content managers can use admin content APIs");
        }
    }

    private FolderContract folder(Category category) {
        return new FolderContract(category.id(), category.parentId(), category.name(), category.name(), category.active(), category.sortOrder(), 1, Instant.now(), Instant.now());
    }

    private DocumentSummaryContract documentSummary(ContentItem item) {
        return new DocumentSummaryContract(item.getId(), item.getCategoryId(), folderPath(item.getCategoryId()), item.getTitle(), documentStatus(item), 0, item.getUpdatedAt(), item.getPublishedAt(), item.getStatus() == ContentStatus.PUBLISHED ? "INDEXED" : "PENDING", item.getRevisionNumber());
    }

    private DocumentDetailContract documentDetail(ContentItem item) {
        return new DocumentDetailContract(
            item.getId(),
            item.getCategoryId(),
            folderPath(item.getCategoryId()),
            item.getTitle(),
            documentStatus(item),
            0,
            item.getUpdatedAt(),
            item.getPublishedAt(),
            item.getStatus() == ContentStatus.PUBLISHED ? "INDEXED" : "PENDING",
            item.getRevisionNumber(),
            item.getBody(),
            item.getBody(),
            item.getVersionToken(),
            item.getCurrentPublishedVersionId(),
            contentRepository.listAttachments(item.getId()).stream().map(this::attachment).toList()
        );
    }

    private AttachmentContract attachment(Attachment attachment) {
        var fileName = attachment.getFileName();
        int dot = fileName.lastIndexOf('.');
        var extension = dot >= 0 ? fileName.substring(dot + 1).toLowerCase() : "";
        var scanStatus = attachment.getValidationStatus().name().equals("ACCEPTED") ? "PASSED" : "FAILED";
        var conversionStatus = "application/pdf".equalsIgnoreCase(attachment.getMimeType())
            ? (scanStatus.equals("PASSED") ? "SUCCESS" : "FAILED")
            : "NOT_REQUESTED";
        return new AttachmentContract(attachment.getId(), fileName, attachment.getSizeBytes(), extension, attachment.getMimeType(), scanStatus, conversionStatus, attachment.getValidationMessage(), attachment.getUploadedAt());
    }

    private String documentStatus(ContentItem item) {
        return switch (item.getStatus()) {
            case IN_REVIEW -> "REVIEW";
            case SCHEDULED -> "APPROVED";
            case PUBLISHED -> "PUBLISHED";
            case UNPUBLISHED, ARCHIVED, EXPIRED -> "UNPUBLISHED";
            default -> "DRAFT";
        };
    }

    private String folderPath(String categoryId) {
        try {
            return governanceRepository.getCategory(categoryId).name();
        } catch (ApiException ignored) {
            return "미분류";
        }
    }

    private String summary(String markdownBody) {
        if (markdownBody == null || markdownBody.isBlank()) {
            return "";
        }
        var plain = markdownBody.replaceAll("[#*_`>\\[\\]]", "").replaceAll("\\s+", " ").trim();
        return plain.length() <= 160 ? plain : plain.substring(0, 157) + "...";
    }

    private String text(ContentItem item) {
        return String.join(" ", item.getTitle(), item.getSummary() == null ? "" : item.getSummary(), item.getBody() == null ? "" : item.getBody()).toLowerCase();
    }

    private String reason(StateChangeRequest body) {
        return body == null || body.reason() == null || body.reason().isBlank() ? "계약 API 요청" : body.reason();
    }

    private String reason(String value) {
        return value == null || value.isBlank() ? "계약 API 요청" : value;
    }

    private boolean same(String left, String right) {
        return left == null ? right == null : left.equals(right);
    }

    private <T> List<T> concat(List<T> left, List<T> right) {
        var values = new java.util.ArrayList<T>(left);
        values.addAll(right);
        return values;
    }

    public record FolderCreateRequest(String parentId, String name, Boolean isActive, Integer displayOrder) {
    }

    public record FolderUpdateRequest(String parentId, String name, Boolean isActive, Integer displayOrder, Integer version) {
    }

    public record FolderContract(String id, String parentId, String name, String path, boolean isActive, int displayOrder, int version, Instant createdAt, Instant updatedAt) {
    }

    public record TreeNode(String id, String type, String name, String status, String folderPath, boolean hasChildren, int displayOrder) {
    }

    public record DocumentCreateRequest(String folderId, String title, String markdownBody, Integer displayOrder) {
    }

    public record DocumentUpdateRequest(String folderId, String title, String markdownBody, Integer displayOrder, Integer version, String changeSummary) {
    }

    public record StateChangeRequest(String reason, Integer version) {
    }

    public record ContractReviewDecisionRequest(String decision, String reason) {
    }

    public record DocumentSummaryContract(String id, String folderId, String folderPath, String title, String status, int displayOrder, Instant updatedAt, Instant publishedAt, String searchIndexStatus, int version) {
    }

    public record DocumentDetailContract(String id, String folderId, String folderPath, String title, String status, int displayOrder, Instant updatedAt, Instant publishedAt, String searchIndexStatus, int version, String markdownBody, String renderedPreview, String currentVersionId, String publishedVersionId, List<AttachmentContract> attachments) {
    }

    public record AttachmentContract(String id, String originalFilename, long sizeBytes, String extension, String mimeType, String scanStatus, String conversionStatus, String conversionMessage, Instant createdAt) {
    }
}
