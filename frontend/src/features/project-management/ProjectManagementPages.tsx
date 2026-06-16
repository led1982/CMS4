import { useState } from "react";
import type { ReactNode } from "react";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import {
  createChangeRequest,
  createDeliverable,
  createMember,
  createRisk,
  createSchedule,
  createScopeRequirement,
  listChangeRequests,
  listDeliverables,
  listMembers,
  listRisks,
  listSchedules,
  listScopeRequirements
} from "./projectApi";

export function SchedulePage() {
  const [refresh, setRefresh] = useState(0);
  const schedules = useApi(listSchedules, [refresh]);
  return (
    <ProjectSection title="Schedule Management" actionLabel="일정 등록" onAction={async () => { await createSchedule(); setRefresh((value) => value + 1); }}>
      {schedules.loading && <LoadingPanel label="일정을 불러오는 중" />}
      {schedules.error && <ErrorState error={schedules.error} />}
      <div className="table-list">
        {schedules.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.phase}</span>
            <span>{item.taskName}</span>
            <span>{item.progressRate}%</span>
            <span className={`badge status-${item.status.toLowerCase().replace("_", "-")}`}>{item.status}</span>
            <span>{item.startDate} - {item.endDate}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

export function ScopePage() {
  const [refresh, setRefresh] = useState(0);
  const scope = useApi(listScopeRequirements, [refresh]);
  return (
    <ProjectSection title="Scope Traceability" actionLabel="요구사항 등록" onAction={async () => { await createScopeRequirement(); setRefresh((value) => value + 1); }}>
      {scope.loading && <LoadingPanel label="범위 항목을 불러오는 중" />}
      {scope.error && <ErrorState error={scope.error} />}
      <div className="table-list">
        {scope.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.requirementId}</span>
            <span>{item.name}</span>
            <span>{item.scopeType}</span>
            <span className={`badge status-${item.status.toLowerCase().replace("_", "-")}`}>{item.status}</span>
            <span>{item.source}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

export function MembersPage() {
  const [refresh, setRefresh] = useState(0);
  const members = useApi(listMembers, [refresh]);
  return (
    <ProjectSection title="Staffing" actionLabel="인력 등록" onAction={async () => { await createMember(); setRefresh((value) => value + 1); }}>
      {members.loading && <LoadingPanel label="인력 정보를 불러오는 중" />}
      {members.error && <ErrorState error={members.error} />}
      <div className="table-list">
        {members.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.name}</span>
            <span>{item.role}</span>
            <span>{item.allocationRate}%</span>
            <span className={`badge status-${item.approvalStatus.toLowerCase()}`}>{item.approvalStatus}</span>
            <span>{item.allocationStart} - {item.allocationEnd}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

export function RiskIssuePage() {
  const [refresh, setRefresh] = useState(0);
  const risks = useApi(listRisks, [refresh]);
  return (
    <ProjectSection title="Risks & Issues" actionLabel="위험 등록" onAction={async () => { await createRisk(); setRefresh((value) => value + 1); }}>
      {risks.loading && <LoadingPanel label="위험/이슈를 불러오는 중" />}
      {risks.error && <ErrorState error={risks.error} />}
      <div className="table-list">
        {risks.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.title}</span>
            <span>{item.type}</span>
            <span>{item.severity}</span>
            <span className={`badge status-${item.status.toLowerCase().replace("_", "-")}`}>{item.status}</span>
            <span>{item.dueDate}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

export function DeliverablesPage() {
  const [refresh, setRefresh] = useState(0);
  const deliverables = useApi(listDeliverables, [refresh]);
  return (
    <ProjectSection title="Deliverables" actionLabel="산출물 등록" onAction={async () => { await createDeliverable(); setRefresh((value) => value + 1); }}>
      {deliverables.loading && <LoadingPanel label="산출물을 불러오는 중" />}
      {deliverables.error && <ErrorState error={deliverables.error} />}
      <div className="table-list">
        {deliverables.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.name}</span>
            <span>{item.type}</span>
            <span>{item.latestVersion ?? "-"}</span>
            <span className={`badge status-${item.status.toLowerCase()}`}>{item.status}</span>
            <span>{item.dueDate}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

export function ChangeRequestsPage() {
  const [refresh, setRefresh] = useState(0);
  const changes = useApi(listChangeRequests, [refresh]);
  return (
    <ProjectSection title="Change Requests" actionLabel="변경 요청 등록" onAction={async () => { await createChangeRequest(); setRefresh((value) => value + 1); }}>
      {changes.loading && <LoadingPanel label="변경 요청을 불러오는 중" />}
      {changes.error && <ErrorState error={changes.error} />}
      <div className="table-list">
        {changes.data?.map((item) => (
          <div className="table-row project-row" key={item.id}>
            <span>{item.targetType} / {item.targetId}</span>
            <span>{item.reason}</span>
            <span>{item.expectedEffect}</span>
            <span className={`badge status-${item.status.toLowerCase()}`}>{item.status}</span>
            <span>{formatDate(item.requestedAt)}</span>
          </div>
        ))}
      </div>
    </ProjectSection>
  );
}

function ProjectSection({ title, actionLabel, onAction, children }: { title: string; actionLabel: string; onAction: () => Promise<void>; children: ReactNode }) {
  const [busy, setBusy] = useState(false);

  async function submit() {
    setBusy(true);
    try {
      await onAction();
    } finally {
      setBusy(false);
    }
  }

  return (
    <section>
      <div className="section-heading">
        <h1>{title}</h1>
        <button type="button" disabled={busy} onClick={submit}>{actionLabel}</button>
      </div>
      {children}
    </section>
  );
}
