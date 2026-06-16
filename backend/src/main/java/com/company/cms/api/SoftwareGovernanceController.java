package com.company.cms.api;

import com.company.cms.api.dto.CmsDtos.DeploymentRecordDto;
import com.company.cms.api.dto.CmsDtos.DeploymentRecordRequest;
import com.company.cms.api.dto.CmsDtos.SoftwareAssetDto;
import com.company.cms.api.dto.CmsDtos.SoftwareAssetRequest;
import com.company.cms.api.dto.CmsDtos.VulnerabilityFindingDto;
import com.company.cms.api.dto.CmsDtos.VulnerabilityRequest;
import com.company.cms.application.governance.SoftwareGovernanceService;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin", "/api/v1/admin"})
public class SoftwareGovernanceController {
    private final SoftwareGovernanceService softwareGovernanceService;
    private final AuthorizationPolicy authorizationPolicy;

    public SoftwareGovernanceController(SoftwareGovernanceService softwareGovernanceService, AuthorizationPolicy authorizationPolicy) {
        this.softwareGovernanceService = softwareGovernanceService;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/software-assets")
    public List<SoftwareAssetDto> softwareAssets(CmsSecurityContext context) {
        ensureAdmin(context);
        return softwareGovernanceService.assets();
    }

    @PostMapping("/software-assets")
    public ResponseEntity<SoftwareAssetDto> createSoftwareAsset(@Valid @RequestBody SoftwareAssetRequest request, CmsSecurityContext context) {
        ensureAdmin(context);
        var asset = softwareGovernanceService.createAsset(request, context);
        return ResponseEntity.created(URI.create("/api/admin/software-assets/" + asset.id())).body(asset);
    }

    @GetMapping("/software-assets/{assetId}/vulnerabilities")
    public List<VulnerabilityFindingDto> vulnerabilities(@PathVariable String assetId, CmsSecurityContext context) {
        ensureAdmin(context);
        return softwareGovernanceService.vulnerabilities(assetId);
    }

    @PostMapping("/software-assets/{assetId}/vulnerabilities")
    public ResponseEntity<VulnerabilityFindingDto> addVulnerability(
        @PathVariable String assetId,
        @Valid @RequestBody VulnerabilityRequest request,
        CmsSecurityContext context
    ) {
        ensureAdmin(context);
        var finding = softwareGovernanceService.addVulnerability(assetId, request, context);
        return ResponseEntity.created(URI.create("/api/admin/software-assets/" + assetId + "/vulnerabilities/" + finding.id())).body(finding);
    }

    @GetMapping("/deployment-records")
    public List<DeploymentRecordDto> deploymentRecords(CmsSecurityContext context) {
        ensureAdmin(context);
        return softwareGovernanceService.deployments();
    }

    @PostMapping("/deployment-records")
    public ResponseEntity<DeploymentRecordDto> createDeploymentRecord(@Valid @RequestBody DeploymentRecordRequest request, CmsSecurityContext context) {
        ensureAdmin(context);
        var record = softwareGovernanceService.createDeployment(request, context);
        return ResponseEntity.created(URI.create("/api/admin/deployment-records/" + record.id())).body(record);
    }

    private void ensureAdmin(CmsSecurityContext context) {
        if (!authorizationPolicy.canAdminister(context)) {
            throw ApiExceptionHandler.ApiException.forbidden("Only administrators can manage governance records");
        }
    }
}
