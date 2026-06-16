package com.company.cms.api;

import static com.company.cms.api.ContractResponses.ok;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.application.operations.OperationsManagementService;
import com.company.cms.application.operations.OperationsManagementService.BackupCreateRequest;
import com.company.cms.application.operations.OperationsManagementService.BackupJob;
import com.company.cms.application.operations.OperationsManagementService.DeploymentRecord;
import com.company.cms.application.operations.OperationsManagementService.DeploymentRecordRequest;
import com.company.cms.application.operations.OperationsManagementService.HealthDetail;
import com.company.cms.application.operations.OperationsManagementService.HealthLive;
import com.company.cms.application.operations.OperationsManagementService.MigrationCreateRequest;
import com.company.cms.application.operations.OperationsManagementService.MigrationJob;
import com.company.cms.application.operations.OperationsManagementService.RestoreRequest;
import com.company.cms.application.operations.OperationsManagementService.SoftwareAsset;
import com.company.cms.application.operations.OperationsManagementService.SoftwareAssetRequest;
import com.company.cms.domain.audit.AuditService;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping
public class OperationsContractController {
    private final OperationsManagementService operationsService;
    private final AuditService auditService;
    private final AuthorizationPolicy authorizationPolicy;

    public OperationsContractController(OperationsManagementService operationsService, AuditService auditService, AuthorizationPolicy authorizationPolicy) {
        this.operationsService = operationsService;
        this.auditService = auditService;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/api/health/live")
    public ContractResponses.Envelope<HealthLive> live(HttpServletRequest request) {
        return ok(operationsService.live(), request);
    }

    @GetMapping("/api/admin/health/detail")
    public ContractResponses.Envelope<HealthDetail> healthDetail(CmsSecurityContext context, HttpServletRequest request) {
        requireOperator(context);
        return ok(operationsService.healthDetail(), request);
    }

    @GetMapping("/api/admin/audit-logs")
    public ContractResponses.PageEnvelope<AuditLogContract> auditLogs(
        @RequestParam(required = false) String targetType,
        @RequestParam(required = false) String targetId,
        @RequestParam(required = false) String action,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        var result = auditService.search(null, targetType, targetId, action, page, size);
        var logs = result.items().stream()
            .map(item -> new AuditLogContract(item.id(), item.actor().id(), primaryRole(context), normalizeAuditAction(item.action()), item.targetType(), item.targetId(), item.summary(), item.requestId(), item.occurredAt()))
            .toList();
        return ContractResponses.page(logs, result.page().page(), result.page().size(), result.page().totalItems(), request);
    }

    @GetMapping("/api/admin/backups")
    public ContractResponses.Envelope<List<BackupJob>> backups(CmsSecurityContext context, HttpServletRequest request) {
        requireOperator(context);
        return ok(operationsService.backupJobs(), request);
    }

    @PostMapping("/api/admin/backups")
    public ResponseEntity<ContractResponses.Envelope<BackupJob>> createBackup(
        @Valid @RequestBody BackupCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        return ResponseEntity.accepted().body(ok(operationsService.createBackup(body), request));
    }

    @PostMapping("/api/admin/restores")
    public ResponseEntity<ContractResponses.Envelope<BackupJob>> restore(
        @Valid @RequestBody RestoreRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        return ResponseEntity.accepted().body(ok(operationsService.restore(body), request));
    }

    @GetMapping("/api/admin/migrations")
    public ContractResponses.Envelope<List<MigrationJob>> migrations(CmsSecurityContext context, HttpServletRequest request) {
        requireOperator(context);
        return ok(operationsService.migrationJobs(), request);
    }

    @PostMapping(path = "/api/admin/migrations", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ContractResponses.Envelope<MigrationJob>> createMigrationJson(
        @RequestBody MigrationCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        return ResponseEntity.accepted().body(ok(operationsService.createMigration(body), request));
    }

    @PostMapping(path = "/api/admin/migrations", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ContractResponses.Envelope<MigrationJob>> createMigrationMultipart(
        @RequestParam String sourceName,
        @RequestParam String sourceFormat,
        @RequestParam String targetEntity,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        var job = operationsService.createMigration(new MigrationCreateRequest(sourceName, sourceFormat, targetEntity, 1, 0, 0));
        return ResponseEntity.accepted().body(ok(job, request));
    }

    @GetMapping("/api/admin/migrations/{migrationJobId}")
    public ContractResponses.Envelope<MigrationJob> migration(
        @PathVariable String migrationJobId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        return ok(operationsService.migrationJob(migrationJobId), request);
    }

    @GetMapping("/api/admin/software-assets")
    public ContractResponses.Envelope<List<SoftwareAsset>> softwareAssets(CmsSecurityContext context, HttpServletRequest request) {
        requireOperator(context);
        return ok(operationsService.softwareAssets(), request);
    }

    @PostMapping("/api/admin/software-assets")
    public ResponseEntity<ContractResponses.Envelope<SoftwareAsset>> createSoftwareAsset(
        @Valid @RequestBody SoftwareAssetRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        var asset = operationsService.createSoftwareAsset(body);
        return ResponseEntity.created(URI.create("/api/admin/software-assets/" + asset.id())).body(ok(asset, request));
    }

    @GetMapping("/api/admin/deployments")
    public ContractResponses.Envelope<List<DeploymentRecord>> deployments(CmsSecurityContext context, HttpServletRequest request) {
        requireOperator(context);
        return ok(operationsService.deployments(), request);
    }

    @PostMapping("/api/admin/deployments")
    public ResponseEntity<ContractResponses.Envelope<DeploymentRecord>> createDeployment(
        @Valid @RequestBody DeploymentRecordRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requireOperator(context);
        var deployment = operationsService.createDeployment(body);
        return ResponseEntity.created(URI.create("/api/admin/deployments/" + deployment.id())).body(ok(deployment, request));
    }

    private void requireOperator(CmsSecurityContext context) {
        if (!authorizationPolicy.canOperate(context)) {
            throw ApiException.forbidden("Only operators or administrators can use operations APIs");
        }
    }

    private String primaryRole(CmsSecurityContext context) {
        var roles = context.currentUser().roles();
        return roles.get(roles.size() - 1).name();
    }

    private String normalizeAuditAction(String action) {
        return switch (action) {
            case "CREATED" -> "CREATE";
            case "UPDATED", "TAXONOMY_CHANGED", "SUBMITTED", "PDF_CONVERSION_REQUESTED" -> "UPDATE";
            case "DELETED", "ATTACHMENT_DELETED" -> "DELETE";
            case "PUBLISHED", "SCHEDULED" -> "PUBLISH";
            case "UNPUBLISHED", "ARCHIVED" -> "UNPUBLISH";
            case "ATTACHMENT_UPLOADED" -> "UPLOAD";
            case "DOWNLOADED" -> "DOWNLOAD";
            case "APPROVED" -> "APPROVE";
            case "REJECTED", "CHANGES_REQUESTED" -> "REJECT";
            default -> "UPDATE";
        };
    }

    public record AuditLogContract(
        String id,
        String actorId,
        String actorRole,
        String action,
        String targetType,
        String targetId,
        String reason,
        String requestId,
        Instant createdAt
    ) {
    }
}
