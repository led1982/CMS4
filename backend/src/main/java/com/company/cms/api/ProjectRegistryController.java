package com.company.cms.api;

import com.company.cms.api.dto.CmsDtos.ProjectRegistryItem;
import com.company.cms.api.dto.CmsDtos.ProjectRegistryRequest;
import com.company.cms.api.dto.CmsDtos.ProjectStatusRequest;
import com.company.cms.application.project.ProjectRegistryService;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/admin/project", "/api/v1/admin/project"})
public class ProjectRegistryController {
    private final ProjectRegistryService projectRegistryService;
    private final AuthorizationPolicy authorizationPolicy;

    public ProjectRegistryController(ProjectRegistryService projectRegistryService, AuthorizationPolicy authorizationPolicy) {
        this.projectRegistryService = projectRegistryService;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/{registryType}")
    public List<ProjectRegistryItem> list(@PathVariable String registryType, CmsSecurityContext context) {
        ensureAdmin(context);
        return projectRegistryService.list(registryType);
    }

    @PostMapping("/{registryType}")
    public ResponseEntity<ProjectRegistryItem> create(
        @PathVariable String registryType,
        @Valid @RequestBody ProjectRegistryRequest request,
        CmsSecurityContext context
    ) {
        ensureAdmin(context);
        var item = projectRegistryService.create(registryType, request, context);
        return ResponseEntity.created(URI.create("/api/admin/project/" + registryType + "/" + item.id())).body(item);
    }

    @PatchMapping("/{registryType}/{itemId}")
    public ProjectRegistryItem updateStatus(
        @PathVariable String registryType,
        @PathVariable String itemId,
        @Valid @RequestBody ProjectStatusRequest request,
        CmsSecurityContext context
    ) {
        ensureAdmin(context);
        return projectRegistryService.updateStatus(registryType, itemId, request, context);
    }

    private void ensureAdmin(CmsSecurityContext context) {
        if (!authorizationPolicy.canAdminister(context)) {
            throw ApiExceptionHandler.ApiException.forbidden("Only administrators can manage project registries");
        }
    }
}
