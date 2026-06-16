package com.company.cms.application.governance;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.api.dto.CmsDtos.DeploymentRecordDto;
import com.company.cms.api.dto.CmsDtos.DeploymentRecordRequest;
import com.company.cms.api.dto.CmsDtos.SoftwareAssetDto;
import com.company.cms.api.dto.CmsDtos.SoftwareAssetRequest;
import com.company.cms.api.dto.CmsDtos.VulnerabilityFindingDto;
import com.company.cms.api.dto.CmsDtos.VulnerabilityRequest;
import com.company.cms.domain.audit.AuditService;
import com.company.cms.security.CmsSecurityContext;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class SoftwareGovernanceService {
    private final ConcurrentHashMap<String, SoftwareAssetDto> assets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CopyOnWriteArrayList<VulnerabilityFindingDto>> vulnerabilities = new ConcurrentHashMap<>();
    private final CopyOnWriteArrayList<DeploymentRecordDto> deployments = new CopyOnWriteArrayList<>();
    private final AuditService auditService;

    public SoftwareGovernanceService(AuditService auditService) {
        this.auditService = auditService;
    }

    @PostConstruct
    void seed() {
        var now = Instant.now();
        var react = new SoftwareAssetDto("asset-react", "React", "18.3.1", "OPEN_SOURCE", "MIT", "프론트엔드 UI", "APPROVED", "SUPPORTED", now, List.of());
        var marked = new SoftwareAssetDto("asset-marked", "marked", "14.1.3", "OPEN_SOURCE", "MIT", "마크다운 렌더링", "APPROVED", "SUPPORTED", now, List.of());
        assets.put(react.id(), react);
        assets.put(marked.id(), marked);
        vulnerabilities.put(react.id(), new CopyOnWriteArrayList<>());
        vulnerabilities.put(marked.id(), new CopyOnWriteArrayList<>(List.of(new VulnerabilityFindingDto(
            "vuln-marked-001",
            marked.id(),
            "CVE-REVIEW-001",
            "MEDIUM",
            "렌더링 입력 검증 정책 확인",
            "업데이트와 sanitization 검증을 릴리스 게이트에 포함",
            "MITIGATING",
            LocalDate.now().plusDays(14),
            null
        ))));
        deployments.add(new DeploymentRecordDto("deploy-seed-001", "TEST", "seed-commit", "build-001", "0.1.0", "PASSED", "APPROVED", "admin", now.minusSeconds(7200), true, isDeploymentBlocked()));
    }

    public List<SoftwareAssetDto> assets() {
        return assets.values().stream()
            .map(asset -> assetWithVulnerabilities(asset.id()))
            .sorted(Comparator.comparing(SoftwareAssetDto::name))
            .toList();
    }

    public SoftwareAssetDto createAsset(SoftwareAssetRequest request, CmsSecurityContext context) {
        var asset = new SoftwareAssetDto(
            "asset-" + UUID.randomUUID(),
            request.name(),
            request.version(),
            request.assetType().toUpperCase(),
            request.licenseName(),
            request.usageScope(),
            request.reviewStatus().toUpperCase(),
            request.supportStatus() == null ? "UNKNOWN" : request.supportStatus().toUpperCase(),
            Instant.now(),
            List.of()
        );
        assets.put(asset.id(), asset);
        vulnerabilities.put(asset.id(), new CopyOnWriteArrayList<>());
        auditService.record(context.currentUser().id(), "CREATE", "SOFTWARE_ASSET", asset.id(), "소프트웨어 자산을 등록했습니다.");
        return asset;
    }

    public List<VulnerabilityFindingDto> vulnerabilities(String assetId) {
        ensureAsset(assetId);
        return vulnerabilities.getOrDefault(assetId, new CopyOnWriteArrayList<>()).stream()
            .sorted(Comparator.comparing(VulnerabilityFindingDto::severity).reversed())
            .toList();
    }

    public VulnerabilityFindingDto addVulnerability(String assetId, VulnerabilityRequest request, CmsSecurityContext context) {
        ensureAsset(assetId);
        var finding = new VulnerabilityFindingDto(
            "vuln-" + UUID.randomUUID(),
            assetId,
            request.externalId(),
            request.severity().toUpperCase(),
            request.impactScope(),
            request.actionPlan(),
            request.status().toUpperCase(),
            request.dueDate(),
            "RESOLVED".equalsIgnoreCase(request.status()) ? Instant.now() : null
        );
        vulnerabilities.computeIfAbsent(assetId, ignored -> new CopyOnWriteArrayList<>()).add(finding);
        auditService.record(context.currentUser().id(), "CREATE", "VULNERABILITY_FINDING", finding.id(), "취약점 조치 대상을 등록했습니다.");
        return finding;
    }

    public List<DeploymentRecordDto> deployments() {
        return deployments.stream()
            .map(record -> new DeploymentRecordDto(
                record.id(),
                record.environment(),
                record.sourceCommit(),
                record.buildNumber(),
                record.artifactVersion(),
                record.testResult(),
                record.approvalStatus(),
                record.deployedBy(),
                record.deployedAt(),
                record.rollbackAvailable(),
                isDeploymentBlocked()
            ))
            .sorted(Comparator.comparing(DeploymentRecordDto::deployedAt).reversed())
            .toList();
    }

    public DeploymentRecordDto createDeployment(DeploymentRecordRequest request, CmsSecurityContext context) {
        boolean blocked = isDeploymentBlocked();
        if (blocked && "APPROVED".equalsIgnoreCase(request.approvalStatus())) {
            throw ApiException.conflict("Open prohibited licenses or unresolved high vulnerabilities block deployment approval");
        }
        var record = new DeploymentRecordDto(
            "deploy-" + UUID.randomUUID(),
            request.environment().toUpperCase(),
            request.sourceCommit(),
            request.buildNumber(),
            request.artifactVersion(),
            request.testResult().toUpperCase(),
            request.approvalStatus().toUpperCase(),
            context.currentUser().id(),
            Instant.now(),
            Boolean.TRUE.equals(request.rollbackAvailable()),
            blocked
        );
        deployments.add(record);
        auditService.record(context.currentUser().id(), "CREATE", "DEPLOYMENT_RECORD", record.id(), "배포 이력을 등록했습니다.");
        return record;
    }

    public boolean isDeploymentBlocked() {
        boolean licenseBlocked = assets.values().stream().anyMatch(asset -> List.of("PROHIBITED", "RESTRICTED").contains(asset.reviewStatus()));
        boolean vulnerabilityBlocked = vulnerabilities.values().stream()
            .flatMap(List::stream)
            .anyMatch(finding -> List.of("HIGH", "CRITICAL").contains(finding.severity()) && !List.of("RESOLVED", "ACCEPTED_RISK").contains(finding.status()));
        return licenseBlocked || vulnerabilityBlocked;
    }

    private SoftwareAssetDto assetWithVulnerabilities(String assetId) {
        var asset = ensureAsset(assetId);
        return new SoftwareAssetDto(
            asset.id(),
            asset.name(),
            asset.version(),
            asset.assetType(),
            asset.licenseName(),
            asset.usageScope(),
            asset.reviewStatus(),
            asset.supportStatus(),
            asset.updatedAt(),
            vulnerabilities(assetId)
        );
    }

    private SoftwareAssetDto ensureAsset(String assetId) {
        var asset = assets.get(assetId);
        if (asset == null) {
            throw ApiException.notFound("Software asset was not found");
        }
        return asset;
    }
}
