import { FormEvent, useState } from "react";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { RoleCode, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { createRoleAssignment, listAudiences, listRoleAssignments } from "./adminApi";

export function AccessAdmin() {
  const [userId, setUserId] = useState("author");
  const [role, setRole] = useState<RoleCode>("AUTHOR");
  const [message, setMessage] = useState<string | null>(null);
  const audiences = useApi(listAudiences, []);
  const assignments = useApi(() => listRoleAssignments(), [message]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    await createRoleAssignment({ userId, role, scopeType: "GLOBAL" });
    setMessage("역할이 배정되었습니다.");
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <h1>권한·대상 관리</h1>
        {message && <p className="inline-success">{message}</p>}
        {(audiences.loading || assignments.loading) && <LoadingPanel />}
        {(audiences.error || assignments.error) && <ErrorState error={(audiences.error ?? assignments.error)!} />}
        <form className="admin-grid" onSubmit={submit}>
          <label>
            사용자 ID
            <input value={userId} onChange={(event) => setUserId(event.target.value)} />
          </label>
          <label>
            역할
            <select value={role} onChange={(event) => setRole(event.target.value as RoleCode)}>
              <option value="AUTHOR">작성자</option>
              <option value="REVIEWER">검수자</option>
              <option value="EDITOR">편집자</option>
              <option value="OPERATOR">운영자</option>
              <option value="ADMINISTRATOR">관리자</option>
            </select>
          </label>
          <button type="submit">역할 배정</button>
        </form>
        <h2>대상 그룹</h2>
        {!audiences.data?.length ? <EmptyState title="등록된 대상 그룹이 없습니다" /> : <div className="tag-cloud">{audiences.data.map((audience) => <span key={audience.id}>{audience.name}</span>)}</div>}
        <h2>역할 배정</h2>
        <div className="table-list">
          {assignments.data?.map((assignment) => (
            <div className="table-row" key={assignment.id}>
              <span>{assignment.user.displayName}</span>
              <span>{assignment.role}</span>
              <span>{assignment.scopeType}</span>
              <span>{assignment.scopeId ?? "GLOBAL"}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
