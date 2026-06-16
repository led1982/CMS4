import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getSystemHealth, getSystemSettings } from "../api/adminContentQueries";

export function AdminSystemHealthPage() {
  const health = useCms4Resource(getSystemHealth, []);
  const settings = useCms4Resource(getSystemSettings, []);
  const data = health.data;
  return (
    <PermissionGuard roles={["OPERATOR", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <h1>시스템 상태</h1>
        {health.loading && <LoadingState title="상태 점검 중" rows={4} />}
        {health.error && <ErrorState title="상태 조회 오류" message={health.error.message} />}
        {data && (
          <div className="cms4-metric-strip">
            {[
              ["API", data.api],
              ["DB", data.database],
              ["File storage", data.fileStorage],
              ["Search", data.searchIndex],
              ["Recent errors", data.recentErrors]
            ].map(([label, value]) => (
              <div className="cms4-metric-card" key={label}>
                <span>{label}</span>
                <strong>{value}</strong>
                <small>{formatCmsDate(data.checkedAt)}</small>
              </div>
            ))}
          </div>
        )}
        <h2>운영 설정</h2>
        {settings.loading && <LoadingState title="설정 로딩" rows={3} />}
        <div className="cms4-admin-table compact">
          {(settings.data ?? []).map((setting) => (
            <div className="cms4-admin-row" key={setting.key}>
              <span>{setting.key}</span>
              <span>{setting.value}</span>
              <span>{setting.secret ? "Secret" : "Plain"}</span>
              <span>{setting.updatedBy}</span>
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
