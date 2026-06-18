import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getAuditLogs } from "../api/adminContentQueries";

export function AdminAuditLogPage() {
  const logs = useCms4Resource(getAuditLogs, []);
  return (
    <PermissionGuard roles={["OPERATOR", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <h1>감사 로그</h1>
        <div className="cms4-filter-bar">
          <input placeholder="Actor" aria-label="Actor filter" />
          <input placeholder="Target type" aria-label="Target type filter" />
          <input type="date" aria-label="Start date" />
        </div>
        {logs.loading && <LoadingState title="감사 로그 로딩" rows={6} />}
        {logs.error && <ErrorState title="감사 로그 오류" message={logs.error.message} />}
        {!logs.loading && (logs.data ?? []).length === 0 && <EmptyState title="감사 로그가 없습니다." message="콘텐츠 변경 또는 운영 작업이 기록되면 표시됩니다." />}
        <div className="cms4-admin-table">
          {(logs.data ?? []).map((log) => (
            <div className="cms4-admin-row" key={log.id}>
              <span>{log.actor}</span>
              <span>{log.action}</span>
              <span>{log.targetType}</span>
              <span>{log.result}</span>
              <span>{formatCmsDate(log.occurredAt)}</span>
              <span>{log.summary}</span>
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
