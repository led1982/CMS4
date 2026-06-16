package com.company.cms.api;

import com.company.cms.api.dto.CmsDtos.AuditEventListResponse;
import com.company.cms.api.dto.CmsDtos.BackupJobDto;
import com.company.cms.api.dto.CmsDtos.BackupRequest;
import com.company.cms.api.dto.CmsDtos.HealthCheckResponse;
import com.company.cms.api.dto.CmsDtos.MigrationBatchDto;
import com.company.cms.api.dto.CmsDtos.MigrationRequest;
import com.company.cms.api.dto.CmsDtos.RestoreRequest;
import com.company.cms.application.operations.OperationsService;
import com.company.cms.domain.audit.AuditService;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping({"/api/ops", "/api/v1/ops"})
public class OperationsController {
    private final OperationsService operationsService;
    private final AuditService auditService;
    private final AuthorizationPolicy authorizationPolicy;

    public OperationsController(OperationsService operationsService, AuditService auditService, AuthorizationPolicy authorizationPolicy) {
        this.operationsService = operationsService;
        this.auditService = auditService;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/health")
    public HealthCheckResponse health(CmsSecurityContext context) {
        ensureOperator(context);
        return operationsService.health();
    }

    @GetMapping("/audit-logs")
    public AuditEventListResponse auditLogs(
        @RequestParam(required = false) String actorUserId,
        @RequestParam(required = false) String targetType,
        @RequestParam(required = false) String targetId,
        @RequestParam(required = false) String action,
        @RequestParam(required = false) Instant from,
        @RequestParam(required = false) Instant to,
        @RequestParam(defaultValue = "0") @Min(0) int page,
        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
        CmsSecurityContext context
    ) {
        ensureOperator(context);
        return auditService.search(actorUserId, targetType, targetId, action, page, size);
    }

    @GetMapping("/backups")
    public List<BackupJobDto> backups(CmsSecurityContext context) {
        ensureOperator(context);
        return operationsService.backups();
    }

    @PostMapping("/backups")
    public ResponseEntity<BackupJobDto> backup(@Valid @RequestBody BackupRequest request, CmsSecurityContext context) {
        ensureOperator(context);
        var job = operationsService.runManualBackup(request, context);
        return ResponseEntity.created(URI.create("/api/ops/backups/" + job.id())).body(job);
    }

    @PostMapping("/restores")
    public BackupJobDto restore(@Valid @RequestBody RestoreRequest request, CmsSecurityContext context) {
        ensureOperator(context);
        return operationsService.restore(request, context);
    }

    @GetMapping("/migrations")
    public List<MigrationBatchDto> migrations(CmsSecurityContext context) {
        ensureOperator(context);
        return operationsService.migrations();
    }

    @PostMapping("/migrations")
    public ResponseEntity<MigrationBatchDto> migrate(@Valid @RequestBody MigrationRequest request, CmsSecurityContext context) {
        ensureOperator(context);
        var batch = operationsService.runMigration(request, context);
        return ResponseEntity.created(URI.create("/api/ops/migrations/" + batch.id())).body(batch);
    }

    private void ensureOperator(CmsSecurityContext context) {
        if (!authorizationPolicy.canOperate(context)) {
            throw ApiExceptionHandler.ApiException.forbidden("Only operators or administrators can access operations data");
        }
    }
}
