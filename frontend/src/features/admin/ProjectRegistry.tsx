import { FormEvent, useMemo, useState } from "react";
import { NavLink, useParams } from "react-router-dom";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { createProjectRegistryItem, listProjectRegistry } from "./registryApi";

const registryLabels: Record<string, string> = {
  schedules: "일정",
  requirements: "요구사항",
  members: "인력",
  risks: "위험·이슈",
  deliverables: "산출물",
  changes: "변경 요청"
};

export function ProjectRegistry() {
  const { registryType = "schedules" } = useParams();
  const [message, setMessage] = useState("");
  const [error, setError] = useState<Error | null>(null);
  const currentType = registryLabels[registryType] ? registryType : "schedules";
  const items = useApi(() => listProjectRegistry(currentType), [currentType, message]);
  const progressDefault = useMemo(() => (currentType === "schedules" ? 10 : undefined), [currentType]);

  async function submitItem(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    try {
      await createProjectRegistryItem(currentType, {
        title: String(form.get("title")),
        owner: String(form.get("owner")),
        status: String(form.get("status")),
        startDate: emptyToUndefined(form.get("startDate")),
        endDate: emptyToUndefined(form.get("endDate")),
        progressPercent: Number(form.get("progressPercent") || progressDefault || 0),
        impactAnalysis: emptyToUndefined(form.get("impactAnalysis")),
        reason: emptyToUndefined(form.get("reason"))
      });
      formElement.reset();
      setMessage(`${registryLabels[currentType]} 항목이 등록되었습니다.`);
    } catch (reason) {
      setError(reason as Error);
    }
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <div className="section-heading">
          <h1>프로젝트 {registryLabels[currentType]}</h1>
          {message && <span className="inline-success">{message}</span>}
        </div>
        <nav className="subnav" aria-label="프로젝트 대장">
          {Object.entries(registryLabels).map(([type, label]) => (
            <NavLink key={type} to={`/admin/project/${type}`}>
              {label}
            </NavLink>
          ))}
        </nav>
        {items.loading && <LoadingPanel label="대장 항목을 불러오는 중" />}
        {(items.error || error) && <ErrorState error={(items.error ?? error)!} />}
        <form className="registry-form" onSubmit={submitItem}>
          <label>
            제목
            <input name="title" required />
          </label>
          <label>
            담당
            <input name="owner" required />
          </label>
          <label>
            상태
            <select name="status" defaultValue={currentType === "changes" ? "RECEIVED" : "IN_PROGRESS"}>
              <option value="IN_PROGRESS">IN_PROGRESS</option>
              <option value="ON_TRACK">ON_TRACK</option>
              <option value="MITIGATING">MITIGATING</option>
              <option value="SUBMITTED">SUBMITTED</option>
              <option value="RECEIVED">RECEIVED</option>
              <option value="APPROVED">APPROVED</option>
              <option value="REJECTED">REJECTED</option>
            </select>
          </label>
          <label>
            시작일
            <input name="startDate" type="date" />
          </label>
          <label>
            종료일
            <input name="endDate" type="date" />
          </label>
          <label>
            진행률
            <input name="progressPercent" min="0" max="100" type="number" defaultValue={progressDefault} />
          </label>
          <label>
            영향도 분석
            <input name="impactAnalysis" />
          </label>
          <label>
            사유
            <input name="reason" />
          </label>
          <button type="submit">등록</button>
        </form>
        <div className="table-list">
          {items.data?.map((item) => (
            <div className="table-row project-row" key={item.id}>
              <span>{item.title}</span>
              <span>{item.owner}</span>
              <span className="badge status-in-review">{item.status}</span>
              <span>{item.progressPercent ?? 0}%</span>
              <span>{item.reason ?? item.impactAnalysis ?? "-"}</span>
              <span>{formatDate(item.updatedAt)}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

function emptyToUndefined(value: FormDataEntryValue | null) {
  const text = value?.toString() ?? "";
  return text.trim() === "" ? undefined : text;
}
