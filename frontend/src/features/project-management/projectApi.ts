import {
  ChangeRequest,
  contractData,
  Deliverable,
  ProjectMember,
  ProjectSchedule,
  RiskIssue,
  ScopeRequirement
} from "../../services/apiClient";

export function listSchedules() {
  return contractData<ProjectSchedule[]>("/api/admin/project-schedules");
}

export function createSchedule() {
  return contractData<ProjectSchedule>("/api/admin/project-schedules", {
    method: "POST",
    body: JSON.stringify({ phase: "구축", taskName: "포털 검색 검증", startDate: "2026-06-16", endDate: "2026-06-30", ownerId: "pm", progressRate: 20 })
  });
}

export function listScopeRequirements() {
  return contractData<ScopeRequirement[]>("/api/admin/scope-requirements");
}

export function createScopeRequirement() {
  return contractData<ScopeRequirement>("/api/admin/scope-requirements", {
    method: "POST",
    body: JSON.stringify({ requirementId: `FR-${Date.now()}`, source: "RFP", name: "신규 추적 항목", scopeType: "NEEDS_REVIEW", ownerId: "pm" })
  });
}

export function listMembers() {
  return contractData<ProjectMember[]>("/api/admin/project-members");
}

export function createMember() {
  return contractData<ProjectMember>("/api/admin/project-members", {
    method: "POST",
    body: JSON.stringify({ name: "신규 담당자", organization: "Delivery", role: "QA", allocationStart: "2026-06-16", allocationEnd: "2026-07-31", allocationRate: 30, responsibility: "검수 지원" })
  });
}

export function listRisks() {
  return contractData<RiskIssue[]>("/api/admin/risk-issues");
}

export function createRisk() {
  return contractData<RiskIssue>("/api/admin/risk-issues", {
    method: "POST",
    body: JSON.stringify({ title: "검색 성능 기준 검증", type: "RISK", cause: "대량 데이터 미확정", impact: "성능 검수 지연", ownerId: "operator", dueDate: "2026-07-10", severity: "MEDIUM" })
  });
}

export function listDeliverables() {
  return contractData<Deliverable[]>("/api/admin/deliverables");
}

export function createDeliverable() {
  return contractData<Deliverable>("/api/admin/deliverables", {
    method: "POST",
    body: JSON.stringify({ name: "주간보고서", type: "REPORT", dueDate: "2026-06-19", ownerId: "pm", approverId: "admin" })
  });
}

export function listChangeRequests() {
  return contractData<ChangeRequest[]>("/api/admin/change-requests");
}

export function createChangeRequest() {
  return contractData<ChangeRequest>("/api/admin/change-requests", {
    method: "POST",
    body: JSON.stringify({ targetType: "REQUIREMENT", targetId: "FR-001", reason: "검색 요약 기준 상세화", expectedEffect: "포털 검색 검수 기준 명확화" })
  });
}
