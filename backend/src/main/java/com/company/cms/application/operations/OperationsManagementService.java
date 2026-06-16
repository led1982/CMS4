package com.company.cms.application.operations;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class OperationsManagementService {
    private final CopyOnWriteArrayList<BackupJob> backupJobs = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<MigrationJob> migrationJobs = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<SoftwareAsset> softwareAssets = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<DeploymentRecord> deployments = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<ProjectSchedule> schedules = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<ScopeRequirement> scopeRequirements = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<ProjectMember> members = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<RiskIssue> risks = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<Deliverable> deliverables = new CopyOnWriteArrayList<>();
    private final CopyOnWriteArrayList<ChangeRequest> changeRequests = new CopyOnWriteArrayList<>();

    public OperationsManagementService() {
        var now = Instant.now();
        backupJobs.add(new BackupJob(id(), "SCHEDULED_BACKUP", "SUCCESS", "DATABASE_AND_FILE_STORAGE", "PASSED", now.minusSeconds(86_400), now.minusSeconds(86_280), null));
        migrationJobs.add(new MigrationJob(id(), "legacy-markdown-export", "CSV", "DOCUMENT", "PARTIAL_FAILED", 128, 124, 3, 1, "3 rows failed required field validation"));
        softwareAssets.add(new SoftwareAsset(id(), "Spring Boot", "3.3.5", "Apache-2.0", "Backend API framework", "OPEN_SOURCE", "APPROVED", "NONE", "정기 패치 채널 유지", now.minusSeconds(3_600)));
        softwareAssets.add(new SoftwareAsset(id(), "marked", "14.1.3", "MIT", "Markdown preview rendering", "OPEN_SOURCE", "APPROVED", "LOW", "sanitize 경계와 함께 사용", now.minusSeconds(3_600)));
        deployments.add(new DeploymentRecord(id(), "local-preview", "build-001", "0.1.0", "DEV", "admin", true, "SUCCESS", now.minusSeconds(7_200), "local-preview:0.1.0"));
        schedules.add(new ProjectSchedule(id(), "분석", "요구사항 범위 확정", LocalDate.now().minusDays(5), LocalDate.now().plusDays(2), "pm", 70, "IN_PROGRESS", null, "주간 회의에서 미확정 항목 확인"));
        scopeRequirements.add(new ScopeRequirement(id(), "FR-001", "RFP", "문서 제목/본문 검색", "IN_SCOPE", "pm", "APPROVED", null));
        members.add(new ProjectMember(id(), "PM User", "Project Office", "PM", LocalDate.now().minusDays(10), LocalDate.now().plusMonths(2), 50, "범위, 일정, 변경관리", "APPROVED"));
        risks.add(new RiskIssue(id(), "PDF 변환 범위 확대", "RISK", "스캔 이미지 PDF 기대 범위 증가", "일정 지연과 검증 범위 증가", "operator", LocalDate.now().plusDays(14), "MEDIUM", "OPEN", "텍스트 기반 PDF만 기본 지원으로 명확화", null));
        deliverables.add(new Deliverable(id(), "요구사항 추적표", "REPORT", LocalDate.now().plusDays(7), "pm", "admin", "SUBMITTED", "v0.1"));
        changeRequests.add(new ChangeRequest(id(), "REQUIREMENT", "FR-013", "PDF 실패 사유 표준화", "검수 오류 메시지 일관성 향상", "REQUESTED", "pm", now.minusSeconds(10_800), null, null));
    }

    public HealthLive live() {
        return new HealthLive("UP");
    }

    public HealthDetail healthDetail() {
        var checkedAt = Instant.now();
        return new HealthDetail(
            "UP",
            List.of(
                new HealthComponent("application", "UP", checkedAt, "CMS API is accepting requests"),
                new HealthComponent("database", "UP", checkedAt, "PostgreSQL profile is configured through Flyway migrations"),
                new HealthComponent("fileStorage", "UP", checkedAt, "Local storage adapter is ready"),
                new HealthComponent("searchIndex", "UP", checkedAt, "PostgreSQL full-text index migration is available")
            )
        );
    }

    public List<BackupJob> backupJobs() {
        return newest(backupJobs);
    }

    public BackupJob createBackup(BackupCreateRequest request) {
        var now = Instant.now();
        var job = new BackupJob(id(), "MANUAL_BACKUP", "SUCCESS", valueOrDefault(request.targetScope(), "DATABASE_AND_FILE_STORAGE"), "PASSED", now, now.plusSeconds(2), null);
        backupJobs.add(job);
        return job;
    }

    public BackupJob restore(RestoreRequest request) {
        if (request.backupJobId() == null || backupJobs.stream().noneMatch(job -> job.id().equals(request.backupJobId()))) {
            throw ApiException.notFound("Backup job was not found");
        }
        var now = Instant.now();
        var job = new BackupJob(id(), "RESTORE", "SUCCESS", "DATABASE_AND_FILE_STORAGE", "PASSED", now, now.plusSeconds(3), null);
        backupJobs.add(job);
        return job;
    }

    public List<MigrationJob> migrationJobs() {
        return newest(migrationJobs);
    }

    public MigrationJob migrationJob(String id) {
        return migrationJobs.stream()
            .filter(job -> job.id().equals(id))
            .findFirst()
            .orElseThrow(() -> ApiException.notFound("Migration job was not found"));
    }

    public MigrationJob createMigration(MigrationCreateRequest request) {
        var total = Math.max(1, request.totalCount() == null ? 24 : request.totalCount());
        var duplicate = request.duplicateCount() == null ? 0 : request.duplicateCount();
        var failure = request.failureCount() == null ? 0 : request.failureCount();
        var success = Math.max(0, total - duplicate - failure);
        var status = failure > 0 ? "PARTIAL_FAILED" : "SUCCESS";
        var job = new MigrationJob(id(), valueOrDefault(request.sourceName(), "manual-upload"), valueOrDefault(request.sourceFormat(), "CSV"), valueOrDefault(request.targetEntity(), "DOCUMENT"), status, total, success, failure, duplicate, failure > 0 ? "실패 행 검증 보고서를 확인하세요." : null);
        migrationJobs.add(job);
        return job;
    }

    public List<SoftwareAsset> softwareAssets() {
        return newest(softwareAssets);
    }

    public SoftwareAsset createSoftwareAsset(SoftwareAssetRequest request) {
        String reviewStatus = "PENDING";
        String severity = "NONE";
        if (request.license() != null && request.license().toLowerCase().contains("agpl")) {
            reviewStatus = "PROHIBITED";
            severity = "HIGH";
        }
        var asset = new SoftwareAsset(id(), request.name(), request.version(), request.license(), request.usageScope(), request.supportType(), reviewStatus, severity, "보안/라이선스 검토 후 운영 반영", Instant.now());
        softwareAssets.add(asset);
        return asset;
    }

    public List<DeploymentRecord> deployments() {
        return newest(deployments);
    }

    public DeploymentRecord createDeployment(DeploymentRecordRequest request) {
        boolean blocked = softwareAssets.stream()
            .anyMatch(asset -> "PROHIBITED".equals(asset.reviewStatus()) || "CRITICAL".equals(asset.vulnerabilitySeverity()));
        var deployment = new DeploymentRecord(
            id(),
            request.sourceCommit(),
            request.buildNumber(),
            request.artifactVersion(),
            valueOrDefault(request.targetEnvironment(), "DEV"),
            request.approvedBy(),
            Boolean.TRUE.equals(request.rollbackAvailable()),
            blocked ? "FAILED" : "SUCCESS",
            Instant.now(),
            Boolean.TRUE.equals(request.rollbackAvailable()) ? request.artifactVersion() + "-previous" : null
        );
        deployments.add(deployment);
        return deployment;
    }

    public List<ProjectSchedule> schedules() {
        return newest(schedules);
    }

    public ProjectSchedule createSchedule(ProjectScheduleRequest request) {
        var progress = request.progressRate() == null ? 0 : request.progressRate();
        var status = progress >= 100 ? "DONE" : progress > 0 ? "IN_PROGRESS" : "PLANNED";
        var schedule = new ProjectSchedule(id(), request.phase(), request.taskName(), request.startDate(), request.endDate(), request.ownerId(), progress, status, null, null);
        schedules.add(schedule);
        return schedule;
    }

    public List<ScopeRequirement> scopeRequirements() {
        return newest(scopeRequirements);
    }

    public ScopeRequirement createScopeRequirement(ScopeRequirementRequest request) {
        var requirement = new ScopeRequirement(id(), request.requirementId(), request.source(), request.name(), request.scopeType(), request.ownerId(), "REGISTERED", null);
        scopeRequirements.add(requirement);
        return requirement;
    }

    public List<ProjectMember> members() {
        return newest(members);
    }

    public ProjectMember createMember(ProjectMemberRequest request) {
        var member = new ProjectMember(id(), request.name(), request.organization(), request.role(), request.allocationStart(), request.allocationEnd(), request.allocationRate(), request.responsibility(), "PENDING");
        members.add(member);
        return member;
    }

    public List<RiskIssue> risks() {
        return newest(risks);
    }

    public RiskIssue createRisk(RiskIssueRequest request) {
        var risk = new RiskIssue(id(), request.title(), request.type(), request.cause(), request.impact(), request.ownerId(), request.dueDate(), request.severity(), "OPEN", null, null);
        risks.add(risk);
        return risk;
    }

    public List<Deliverable> deliverables() {
        return newest(deliverables);
    }

    public Deliverable createDeliverable(DeliverableRequest request) {
        var deliverable = new Deliverable(id(), request.name(), request.type(), request.dueDate(), request.ownerId(), request.approverId(), "PLANNED", "v0.1");
        deliverables.add(deliverable);
        return deliverable;
    }

    public List<ChangeRequest> changeRequests() {
        return newest(changeRequests);
    }

    public ChangeRequest createChangeRequest(ChangeRequestCreateRequest request, String requestedBy) {
        var changeRequest = new ChangeRequest(id(), request.targetType(), request.targetId(), request.reason(), request.expectedEffect(), "REQUESTED", requestedBy, Instant.now(), null, null);
        changeRequests.add(changeRequest);
        return changeRequest;
    }

    public ChangeRequest impactAnalysis(String changeRequestId, ImpactAnalysisRequest request) {
        var current = changeRequest(changeRequestId);
        var updated = new ChangeRequest(current.id(), current.targetType(), current.targetId(), current.reason(), current.expectedEffect(), "ANALYZED", current.requestedBy(), current.requestedAt(), String.join(" / ", request.impactScope(), request.impactSchedule(), request.impactStaffing(), request.impactDeliverable()), current.decisionReason());
        replace(changeRequests, current, updated);
        return updated;
    }

    public ChangeRequest decision(String changeRequestId, ChangeDecisionRequest request) {
        var current = changeRequest(changeRequestId);
        if (!"ANALYZED".equals(current.status())) {
            throw ApiException.conflict("Impact analysis must be completed before decision");
        }
        var updated = new ChangeRequest(current.id(), current.targetType(), current.targetId(), current.reason(), current.expectedEffect(), request.decision(), current.requestedBy(), current.requestedAt(), current.impactAnalysis(), request.reason());
        replace(changeRequests, current, updated);
        return updated;
    }

    private ChangeRequest changeRequest(String id) {
        return changeRequests.stream()
            .filter(request -> request.id().equals(id))
            .findFirst()
            .orElseThrow(() -> ApiException.notFound("Change request was not found"));
    }

    private <T> List<T> newest(CopyOnWriteArrayList<T> values) {
        return values.stream()
            .sorted(Comparator.comparing(this::sortInstant).reversed())
            .toList();
    }

    private Instant sortInstant(Object value) {
        if (value instanceof BackupJob item) {
            return item.startedAt();
        }
        if (value instanceof DeploymentRecord item) {
            return item.deployedAt();
        }
        if (value instanceof SoftwareAsset item) {
            return item.lastCheckedAt();
        }
        if (value instanceof ChangeRequest item) {
            return item.requestedAt();
        }
        return Instant.EPOCH;
    }

    private <T> void replace(CopyOnWriteArrayList<T> values, T current, T updated) {
        int index = values.indexOf(current);
        if (index >= 0) {
            values.set(index, updated);
        }
    }

    private String id() {
        return UUID.randomUUID().toString();
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    public record HealthLive(String status) {
    }

    public record HealthDetail(String overallStatus, List<HealthComponent> components) {
    }

    public record HealthComponent(String name, String status, Instant checkedAt, String message) {
    }

    public record BackupCreateRequest(String targetScope, String reason) {
    }

    public record RestoreRequest(String backupJobId, String reason, Boolean createPreRestoreBackup) {
    }

    public record BackupJob(String id, String jobType, String status, String targetScope, String verificationResult, Instant startedAt, Instant finishedAt, String failureMessage) {
    }

    public record MigrationCreateRequest(String sourceName, String sourceFormat, String targetEntity, Integer totalCount, Integer failureCount, Integer duplicateCount) {
    }

    public record MigrationJob(String id, String sourceName, String sourceFormat, String targetEntity, String status, int totalCount, int successCount, int failureCount, int duplicateCount, String errorSummary) {
    }

    public record SoftwareAssetRequest(String name, String version, String license, String usageScope, String supportType) {
    }

    public record SoftwareAsset(String id, String name, String version, String license, String usageScope, String supportType, String reviewStatus, String vulnerabilitySeverity, String remediationPlan, Instant lastCheckedAt) {
    }

    public record DeploymentRecordRequest(String sourceCommit, String buildNumber, String artifactVersion, String targetEnvironment, String approvedBy, Boolean rollbackAvailable) {
    }

    public record DeploymentRecord(String id, String sourceCommit, String buildNumber, String artifactVersion, String targetEnvironment, String approvedBy, boolean rollbackAvailable, String status, Instant deployedAt, String rollbackReference) {
    }

    public record ProjectScheduleRequest(String phase, String taskName, LocalDate startDate, LocalDate endDate, String ownerId, Integer progressRate) {
    }

    public record ProjectSchedule(String id, String phase, String taskName, LocalDate startDate, LocalDate endDate, String ownerId, int progressRate, String status, String delayReason, String mitigationPlan) {
    }

    public record ScopeRequirementRequest(String requirementId, String source, String name, String scopeType, String ownerId) {
    }

    public record ScopeRequirement(String id, String requirementId, String source, String name, String scopeType, String ownerId, String status, String changeReason) {
    }

    public record ProjectMemberRequest(String name, String organization, String role, LocalDate allocationStart, LocalDate allocationEnd, int allocationRate, String responsibility) {
    }

    public record ProjectMember(String id, String name, String organization, String role, LocalDate allocationStart, LocalDate allocationEnd, int allocationRate, String responsibility, String approvalStatus) {
    }

    public record RiskIssueRequest(String title, String type, String cause, String impact, String ownerId, LocalDate dueDate, String severity) {
    }

    public record RiskIssue(String id, String title, String type, String cause, String impact, String ownerId, LocalDate dueDate, String severity, String status, String actionResult, String reopenReason) {
    }

    public record DeliverableRequest(String name, String type, LocalDate dueDate, String ownerId, String approverId) {
    }

    public record Deliverable(String id, String name, String type, LocalDate dueDate, String ownerId, String approverId, String status, String latestVersion) {
    }

    public record ChangeRequestCreateRequest(String targetType, String targetId, String reason, String expectedEffect) {
    }

    public record ChangeRequest(String id, String targetType, String targetId, String reason, String expectedEffect, String status, String requestedBy, Instant requestedAt, String impactAnalysis, String decisionReason) {
    }

    public record ImpactAnalysisRequest(String impactScope, String impactSchedule, String impactStaffing, String impactDeliverable) {
    }

    public record ChangeDecisionRequest(String decision, String reason) {
    }
}
