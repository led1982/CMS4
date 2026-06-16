package com.company.cms.api;

import static com.company.cms.api.ContractResponses.ok;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.domain.content.Attachment;
import com.company.cms.domain.content.ContentItem;
import com.company.cms.infrastructure.persistence.ContentRepository;
import com.company.cms.infrastructure.persistence.GovernanceRepository;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/portal")
public class PortalContractController {
    private final ContentRepository contentRepository;
    private final GovernanceRepository governanceRepository;
    private final AuthorizationPolicy authorizationPolicy;

    public PortalContractController(
        ContentRepository contentRepository,
        GovernanceRepository governanceRepository,
        AuthorizationPolicy authorizationPolicy
    ) {
        this.contentRepository = contentRepository;
        this.governanceRepository = governanceRepository;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/tree")
    public ContractResponses.Envelope<List<TreeNode>> tree(
        @RequestParam(required = false) String parentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var folders = governanceRepository.listCategories(false).stream()
            .filter(category -> same(category.parentId(), parentId))
            .map(category -> new TreeNode(category.id(), "FOLDER", category.name(), null, category.name(), hasPortalChildren(category.id(), context), category.sortOrder()))
            .toList();
        var documents = contentRepository.list().stream()
            .filter(item -> same(item.getCategoryId(), parentId))
            .filter(item -> authorizationPolicy.canViewPortalContent(context, item))
            .sorted(Comparator.comparing(ContentItem::getTitle))
            .map(item -> new TreeNode(item.getId(), "DOCUMENT", item.getTitle(), item.getStatus().name(), folderPath(item.getCategoryId()), false, 0))
            .toList();
        return ok(concat(folders, documents), request);
    }

    @GetMapping("/search")
    public ContractResponses.PageEnvelope<SearchResult> search(
        @RequestParam String q,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        if (q == null || q.isBlank() || q.length() > 100) {
            throw ApiException.badRequest("INVALID_SEARCH_QUERY", "Search keyword must be 1 to 100 characters");
        }
        var normalized = q.trim().toLowerCase();
        var filtered = contentRepository.list().stream()
            .filter(item -> authorizationPolicy.canViewPortalContent(context, item))
            .filter(item -> text(item).contains(normalized))
            .sorted(Comparator.comparing(ContentItem::getUpdatedAt).reversed())
            .toList();
        int from = Math.min(page * size, filtered.size());
        int to = Math.min(from + size, filtered.size());
        var results = filtered.subList(from, to).stream()
            .map(item -> new SearchResult(item.getId(), item.getTitle(), folderPath(item.getCategoryId()), summary(item), item.getUpdatedAt()))
            .toList();
        return ContractResponses.page(results, page, size, filtered.size(), request);
    }

    @GetMapping("/documents/{documentId}")
    public ContractResponses.Envelope<PortalDocument> document(
        @PathVariable String documentId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        var item = contentRepository.get(documentId);
        if (!authorizationPolicy.canViewPortalContent(context, item)) {
            throw ApiException.forbidden("Published document is unavailable");
        }
        return ok(new PortalDocument(
            item.getId(),
            item.getTitle(),
            item.getBody(),
            folderPath(item.getCategoryId()),
            item.getPublishedAt(),
            item.getUpdatedAt(),
            contentRepository.listAttachments(item.getId()).stream().map(this::attachment).toList()
        ), request);
    }

    private boolean hasPortalChildren(String categoryId, CmsSecurityContext context) {
        return governanceRepository.listCategories(false).stream().anyMatch(category -> same(category.parentId(), categoryId))
            || contentRepository.list().stream().anyMatch(item -> same(item.getCategoryId(), categoryId) && authorizationPolicy.canViewPortalContent(context, item));
    }

    private String folderPath(String categoryId) {
        try {
            return governanceRepository.getCategory(categoryId).name();
        } catch (ApiException ignored) {
            return "미분류";
        }
    }

    private String text(ContentItem item) {
        return String.join(" ", item.getTitle(), item.getSummary() == null ? "" : item.getSummary(), item.getBody() == null ? "" : item.getBody()).toLowerCase();
    }

    private String summary(ContentItem item) {
        if (item.getSummary() != null && !item.getSummary().isBlank()) {
            return item.getSummary();
        }
        var body = item.getBody() == null ? "" : item.getBody().replaceAll("[#*_`>\\[\\]]", "").trim();
        return body.length() <= 160 ? body : body.substring(0, 157) + "...";
    }

    private ContractAttachment attachment(Attachment attachment) {
        var fileName = attachment.getFileName();
        int dot = fileName.lastIndexOf('.');
        var extension = dot >= 0 ? fileName.substring(dot + 1).toLowerCase() : "";
        return new ContractAttachment(
            attachment.getId(),
            fileName,
            attachment.getSizeBytes(),
            extension,
            attachment.getMimeType(),
            attachment.getValidationStatus().name().equals("ACCEPTED") ? "PASSED" : "FAILED",
            "application/pdf".equalsIgnoreCase(attachment.getMimeType()) ? "SUCCESS" : "NOT_REQUESTED",
            attachment.getValidationMessage(),
            attachment.getUploadedAt()
        );
    }

    private boolean same(String left, String right) {
        return left == null ? right == null : left.equals(right);
    }

    private <T> List<T> concat(List<T> left, List<T> right) {
        var values = new java.util.ArrayList<T>(left);
        values.addAll(right);
        return values;
    }

    public record TreeNode(String id, String type, String name, String status, String folderPath, boolean hasChildren, int displayOrder) {
    }

    public record SearchResult(String documentId, String title, String folderPath, String summary, Instant updatedAt) {
    }

    public record PortalDocument(String id, String title, String renderedBody, String folderPath, Instant publishedAt, Instant updatedAt, List<ContractAttachment> attachments) {
    }

    public record ContractAttachment(String id, String originalFilename, long sizeBytes, String extension, String mimeType, String scanStatus, String conversionStatus, String conversionMessage, Instant createdAt) {
    }
}
