package com.company.cms.application.project;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.api.dto.CmsDtos.ProjectRegistryItem;
import com.company.cms.api.dto.CmsDtos.ProjectRegistryRequest;
import com.company.cms.api.dto.CmsDtos.ProjectStatusRequest;
import com.company.cms.domain.audit.AuditService;
import com.company.cms.security.CmsSecurityContext;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class ProjectRegistryService {
    private static final List<String> REGISTRY_TYPES = List.of("schedules", "requirements", "members", "risks", "deliverables", "changes");

    private final Map<String, CopyOnWriteArrayList<ProjectRegistryItem>> registries = new ConcurrentHashMap<>();
    private final AuditService auditService;

    public ProjectRegistryService(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostConstruct
    void seed() {
        REGISTRY_TYPES.forEach(type -> registries.put(type, new CopyOnWriteArrayList<>()));
        registries.get("schedules").add(new ProjectRegistryItem("project-schedule-001", "schedules", "MVP 콘텐츠 작성·발행 검증", "PM", "IN_PROGRESS", LocalDate.now().minusDays(3), LocalDate.now().plusDays(10), 55, null, "P1 콘텐츠 흐름 우선 검증", Instant.now()));
        registries.get("requirements").add(new ProjectRegistryItem("project-requirement-001", "requirements", "FR-019 포털 검색", "Analyst", "ON_TRACK", null, null, 100, null, "권한 기반 결과 제한 포함", Instant.now()));
        registries.get("members").add(new ProjectRegistryItem("project-member-001", "members", "운영 담당자 투입", "PM", "APPROVED", LocalDate.now(), LocalDate.now().plusMonths(1), 100, null, "운영 검증 담당", Instant.now()));
        registries.get("risks").add(new ProjectRegistryItem("project-risk-001", "risks", "PDF 변환 범위 제한", "Tech Lead", "MITIGATING", null, LocalDate.now().plusDays(7), 30, null, "암호화·손상 PDF 실패 사유 명시", Instant.now()));
        registries.get("deliverables").add(new ProjectRegistryItem("project-deliverable-001", "deliverables", "운영 점검 Runbook", "Operator", "SUBMITTED", null, LocalDate.now().plusDays(5), 80, null, "백업·복구 절차 포함", Instant.now()));
        registries.get("changes").add(new ProjectRegistryItem("project-change-001", "changes", "즉시 삭제 정책 확정", "PM", "APPROVED", null, null, 100, "포털, 검색, 다운로드에서 즉시 제외하고 감사와 백업으로 추적", "명확화 답변 반영", Instant.now()));
    }

    public List<ProjectRegistryItem> list(String registryType) {
        String type = normalizeType(registryType);
        return registries.get(type).stream()
            .sorted(Comparator.comparing(ProjectRegistryItem::updatedAt).reversed())
            .toList();
    }

    public ProjectRegistryItem create(String registryType, ProjectRegistryRequest request, CmsSecurityContext context) {
        String type = normalizeType(registryType);
        validate(type, request.status(), request.startDate(), request.endDate(), request.impactAnalysis());
        var item = new ProjectRegistryItem(
            "project-" + type + "-" + UUID.randomUUID(),
            type,
            request.title(),
            request.owner(),
            request.status().toUpperCase(Locale.ROOT),
            request.startDate(),
            request.endDate(),
            request.progressPercent(),
            request.impactAnalysis(),
            request.reason(),
            Instant.now()
        );
        registries.get(type).add(item);
        auditService.record(context.currentUser().id(), "CREATE", "PROJECT_" + type.toUpperCase(Locale.ROOT), item.id(), "프로젝트 대장 항목을 등록했습니다.");
        return item;
    }

    public ProjectRegistryItem updateStatus(String registryType, String itemId, ProjectStatusRequest request, CmsSecurityContext context) {
        String type = normalizeType(registryType);
        var item = registries.get(type).stream()
            .filter(candidate -> candidate.id().equals(itemId))
            .findFirst()
            .orElseThrow(() -> ApiException.notFound("Project registry item was not found"));
        validate(type, request.status(), item.startDate(), item.endDate(), request.impactAnalysis() == null ? item.impactAnalysis() : request.impactAnalysis());
        registries.get(type).remove(item);
        var updated = new ProjectRegistryItem(
            item.id(),
            item.registryType(),
            item.title(),
            item.owner(),
            request.status().toUpperCase(Locale.ROOT),
            item.startDate(),
            item.endDate(),
            item.progressPercent(),
            request.impactAnalysis() == null ? item.impactAnalysis() : request.impactAnalysis(),
            request.reason(),
            Instant.now()
        );
        registries.get(type).add(updated);
        auditService.record(context.currentUser().id(), "UPDATE", "PROJECT_" + type.toUpperCase(Locale.ROOT), updated.id(), "프로젝트 대장 상태를 변경했습니다.");
        return updated;
    }

    private String normalizeType(String registryType) {
        String type = registryType.toLowerCase(Locale.ROOT);
        if (!REGISTRY_TYPES.contains(type)) {
            throw ApiException.notFound("Project registry type was not found");
        }
        return type;
    }

    private void validate(String registryType, String status, LocalDate startDate, LocalDate endDate, String impactAnalysis) {
        if ("schedules".equals(registryType) && startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw ApiException.badRequest("INVALID_SCHEDULE_RANGE", "Project schedule end date cannot be earlier than start date");
        }
        if ("changes".equals(registryType) && "APPROVED".equalsIgnoreCase(status) && (impactAnalysis == null || impactAnalysis.isBlank())) {
            throw ApiException.badRequest("MISSING_IMPACT_ANALYSIS", "Change requests require impact analysis before approval");
        }
    }
}
