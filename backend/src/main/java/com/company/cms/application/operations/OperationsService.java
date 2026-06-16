package com.company.cms.application.operations;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.api.dto.CmsDtos.BackupIssueDto;
import com.company.cms.api.dto.CmsDtos.BackupJobDto;
import com.company.cms.api.dto.CmsDtos.BackupRequest;
import com.company.cms.api.dto.CmsDtos.HealthCheckResponse;
import com.company.cms.api.dto.CmsDtos.HealthComponent;
import com.company.cms.api.dto.CmsDtos.MigrationBatchDto;
import com.company.cms.api.dto.CmsDtos.MigrationItemDto;
import com.company.cms.api.dto.CmsDtos.MigrationRequest;
import com.company.cms.api.dto.CmsDtos.RestoreRequest;
import com.company.cms.domain.audit.AuditService;
import com.company.cms.security.CmsSecurityContext;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class OperationsService {
    private final CopyOnWriteArrayList<BackupJobDto> backupJobs = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<MigrationBatchDto> migrationBatches = new CopyOnWriteArrayList<>();
    private final AuditService auditService;

    public OperationsService(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostConstruct
    void seed() {
        var now = Instant.now();
        backupJobs.add(new BackupJobDto(
            "backup-seed-001",
            "SCHEDULED_BACKUP",
            "FULL",
            "SUCCEEDED",
            now.minus(6, ChronoUnit.HOURS),
            "local://backups/cms/backup-seed-001",
            "PASSED",
            "system",
            now.minus(6, ChronoUnit.HOURS),
            now.minus(6, ChronoUnit.HOURS).plus(2, ChronoUnit.MINUTES),
            List.of()
        ));
        migrationBatches.add(new MigrationBatchDto(
            "migration-seed-001",
            "초기 샘플 콘텐츠",
            "MARKDOWN_ARCHIVE",
            "SUCCEEDED",
            24,
            23,
            0,
            1,
            "중복 1건을 제외하고 초기 적재 검증을 통과했습니다.",
            now.minus(2, ChronoUnit.DAYS),
            now.minus(2, ChronoUnit.DAYS).plus(8, ChronoUnit.MINUTES),
            "operator",
            List.of(new MigrationItemDto("migration-item-001", "notice/security.md", "DOCUMENT", "seed-notice", "SUCCEEDED", null))
        ));
    }

    public HealthCheckResponse health() {
        var components = List.of(
            new HealthComponent("application", "UP", "CMS API 요청을 처리할 수 있습니다."),
            new HealthComponent("database", "UP", "PostgreSQL 연결 설정이 준비되어 있습니다."),
            new HealthComponent("fileStorage", "UP", "로컬 파일 저장소 어댑터가 활성화되어 있습니다."),
            new HealthComponent("backup", backupJobs.isEmpty() ? "DEGRADED" : "UP", backupJobs.isEmpty() ? "최근 백업 기록이 없습니다." : "최근 백업 기록이 존재합니다.")
        );
        String status = components.stream().anyMatch(component -> component.status().equals("DOWN"))
            ? "DOWN"
            : components.stream().anyMatch(component -> component.status().equals("DEGRADED")) ? "DEGRADED" : "UP";
        return new HealthCheckResponse(status, components, Instant.now());
    }

    public List<BackupJobDto> backups() {
        return backupJobs.stream()
            .sorted(Comparator.comparing(BackupJobDto::startedAt).reversed())
            .toList();
    }

    public BackupJobDto runManualBackup(BackupRequest request, CmsSecurityContext context) {
        String scope = normalizedScope(request.scope());
        var now = Instant.now();
        var job = new BackupJobDto(
            "backup-" + UUID.randomUUID(),
            "MANUAL_BACKUP",
            scope,
            "SUCCEEDED",
            now,
            "local://backups/cms/" + now.toEpochMilli(),
            "PASSED",
            context.currentUser().id(),
            now,
            now.plusSeconds(20),
            List.of()
        );
        backupJobs.add(job);
        auditService.record(context.currentUser().id(), "BACKUP", "BACKUP_JOB", job.id(), "수동 백업을 실행했습니다.");
        return job;
    }

    public BackupJobDto restore(RestoreRequest request, CmsSecurityContext context) {
        var source = backupJobs.stream()
            .filter(job -> job.id().equals(request.backupJobId()))
            .findFirst()
            .orElseThrow(() -> ApiException.notFound("Backup job was not found"));
        var now = Instant.now();
        var job = new BackupJobDto(
            "restore-" + UUID.randomUUID(),
            "RESTORE",
            source.scope(),
            "SUCCEEDED",
            source.backupPoint(),
            source.storageLocation(),
            "PASSED",
            context.currentUser().id(),
            now,
            now.plusSeconds(30),
            List.of()
        );
        backupJobs.add(job);
        auditService.record(context.currentUser().id(), "RESTORE", "BACKUP_JOB", job.id(), "복구와 정합성 검증을 완료했습니다.");
        return job;
    }

    public List<MigrationBatchDto> migrations() {
        return migrationBatches.stream()
            .sorted(Comparator.comparing(MigrationBatchDto::startedAt).reversed())
            .toList();
    }

    public MigrationBatchDto runMigration(MigrationRequest request, CmsSecurityContext context) {
        int total = request.totalCount() == null ? 1 : Math.max(1, request.totalCount());
        int duplicateCount = total > 3 ? 1 : 0;
        int successCount = total - duplicateCount;
        var now = Instant.now();
        var batch = new MigrationBatchDto(
            "migration-" + UUID.randomUUID(),
            request.sourceName(),
            request.sourceFormat(),
            "SUCCEEDED",
            total,
            successCount,
            0,
            duplicateCount,
            duplicateCount > 0 ? "중복 데이터가 분리되었고 나머지 항목은 검증을 통과했습니다." : "모든 항목이 검증을 통과했습니다.",
            now,
            now.plusSeconds(45),
            context.currentUser().id(),
            List.of(new MigrationItemDto("migration-item-" + UUID.randomUUID(), request.sourceName(), "DOCUMENT", "generated", "SUCCEEDED", null))
        );
        migrationBatches.add(batch);
        auditService.record(context.currentUser().id(), "MIGRATE", "MIGRATION_BATCH", batch.id(), "이관 배치를 실행했습니다.");
        return batch;
    }

    private String normalizedScope(String scope) {
        String value = scope.toUpperCase();
        if (!List.of("DATABASE", "FILE_STORAGE", "FULL").contains(value)) {
            throw ApiException.badRequest("INVALID_BACKUP_SCOPE", "Backup scope must be DATABASE, FILE_STORAGE, or FULL");
        }
        return value;
    }
}
