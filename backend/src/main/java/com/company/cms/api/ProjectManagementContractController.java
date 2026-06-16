package com.company.cms.api;

import static com.company.cms.api.ContractResponses.ok;
import static com.company.cms.api.ContractResponses.operation;

import com.company.cms.api.ApiExceptionHandler.ApiException;
import com.company.cms.application.operations.OperationsManagementService;
import com.company.cms.application.operations.OperationsManagementService.ChangeDecisionRequest;
import com.company.cms.application.operations.OperationsManagementService.ChangeRequest;
import com.company.cms.application.operations.OperationsManagementService.ChangeRequestCreateRequest;
import com.company.cms.application.operations.OperationsManagementService.Deliverable;
import com.company.cms.application.operations.OperationsManagementService.DeliverableRequest;
import com.company.cms.application.operations.OperationsManagementService.ImpactAnalysisRequest;
import com.company.cms.application.operations.OperationsManagementService.ProjectMember;
import com.company.cms.application.operations.OperationsManagementService.ProjectMemberRequest;
import com.company.cms.application.operations.OperationsManagementService.ProjectSchedule;
import com.company.cms.application.operations.OperationsManagementService.ProjectScheduleRequest;
import com.company.cms.application.operations.OperationsManagementService.RiskIssue;
import com.company.cms.application.operations.OperationsManagementService.RiskIssueRequest;
import com.company.cms.application.operations.OperationsManagementService.ScopeRequirement;
import com.company.cms.application.operations.OperationsManagementService.ScopeRequirementRequest;
import com.company.cms.security.AuthorizationPolicy;
import com.company.cms.security.CmsSecurityContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class ProjectManagementContractController {
    private final OperationsManagementService operationsService;
    private final AuthorizationPolicy authorizationPolicy;

    public ProjectManagementContractController(OperationsManagementService operationsService, AuthorizationPolicy authorizationPolicy) {
        this.operationsService = operationsService;
        this.authorizationPolicy = authorizationPolicy;
    }

    @GetMapping("/project-schedules")
    public ContractResponses.Envelope<List<ProjectSchedule>> schedules(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.schedules(), request);
    }

    @PostMapping("/project-schedules")
    public ResponseEntity<ContractResponses.Envelope<ProjectSchedule>> createSchedule(
        @Valid @RequestBody ProjectScheduleRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createSchedule(body);
        return ResponseEntity.created(URI.create("/api/admin/project-schedules/" + created.id())).body(ok(created, request));
    }

    @GetMapping("/scope-requirements")
    public ContractResponses.Envelope<List<ScopeRequirement>> scopeRequirements(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.scopeRequirements(), request);
    }

    @PostMapping("/scope-requirements")
    public ResponseEntity<ContractResponses.Envelope<ScopeRequirement>> createScopeRequirement(
        @Valid @RequestBody ScopeRequirementRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createScopeRequirement(body);
        return ResponseEntity.created(URI.create("/api/admin/scope-requirements/" + created.id())).body(ok(created, request));
    }

    @GetMapping("/project-members")
    public ContractResponses.Envelope<List<ProjectMember>> members(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.members(), request);
    }

    @PostMapping("/project-members")
    public ResponseEntity<ContractResponses.Envelope<ProjectMember>> createMember(
        @Valid @RequestBody ProjectMemberRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createMember(body);
        return ResponseEntity.created(URI.create("/api/admin/project-members/" + created.id())).body(ok(created, request));
    }

    @GetMapping("/risk-issues")
    public ContractResponses.Envelope<List<RiskIssue>> risks(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.risks(), request);
    }

    @PostMapping("/risk-issues")
    public ResponseEntity<ContractResponses.Envelope<RiskIssue>> createRisk(
        @Valid @RequestBody RiskIssueRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createRisk(body);
        return ResponseEntity.created(URI.create("/api/admin/risk-issues/" + created.id())).body(ok(created, request));
    }

    @GetMapping("/deliverables")
    public ContractResponses.Envelope<List<Deliverable>> deliverables(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.deliverables(), request);
    }

    @PostMapping(path = "/deliverables", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ContractResponses.Envelope<Deliverable>> createDeliverableJson(
        @Valid @RequestBody DeliverableRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createDeliverable(body);
        return ResponseEntity.created(URI.create("/api/admin/deliverables/" + created.id())).body(ok(created, request));
    }

    @PostMapping(path = "/deliverables", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ContractResponses.Envelope<Deliverable>> createDeliverableMultipart(
        @RequestParam String name,
        @RequestParam String type,
        @RequestParam LocalDate dueDate,
        @RequestParam String ownerId,
        @RequestParam String approverId,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createDeliverable(new DeliverableRequest(name, type, dueDate, ownerId, approverId));
        return ResponseEntity.created(URI.create("/api/admin/deliverables/" + created.id())).body(ok(created, request));
    }

    @GetMapping("/change-requests")
    public ContractResponses.Envelope<List<ChangeRequest>> changeRequests(CmsSecurityContext context, HttpServletRequest request) {
        requirePm(context);
        return ok(operationsService.changeRequests(), request);
    }

    @PostMapping("/change-requests")
    public ResponseEntity<ContractResponses.Envelope<ChangeRequest>> createChangeRequest(
        @Valid @RequestBody ChangeRequestCreateRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        var created = operationsService.createChangeRequest(body, context.currentUser().id());
        return ResponseEntity.created(URI.create("/api/admin/change-requests/" + created.id())).body(ok(created, request));
    }

    @PostMapping("/change-requests/{changeRequestId}/impact-analysis")
    public ContractResponses.OperationResponse impactAnalysis(
        @PathVariable String changeRequestId,
        @Valid @RequestBody ImpactAnalysisRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        operationsService.impactAnalysis(changeRequestId, body);
        return operation("영향도 분석이 등록되었습니다.", request);
    }

    @PostMapping("/change-requests/{changeRequestId}/decision")
    public ContractResponses.OperationResponse decision(
        @PathVariable String changeRequestId,
        @Valid @RequestBody ChangeDecisionRequest body,
        CmsSecurityContext context,
        HttpServletRequest request
    ) {
        requirePm(context);
        operationsService.decision(changeRequestId, body);
        return operation("변경 요청 결정이 저장되었습니다.", request);
    }

    private void requirePm(CmsSecurityContext context) {
        if (!authorizationPolicy.canManageProject(context)) {
            throw ApiException.forbidden("Only project managers or administrators can use project APIs");
        }
    }
}
