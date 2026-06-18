import { useState } from "react";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { createBackup, getBackups } from "../api/adminContentQueries";

export function AdminBackupRestoreGuidePage() {
  const backups = useCms4Resource(getBackups, []);
  const [message, setMessage] = useState("");

  async function runBackup() {
    try {
      const backup = await createBackup();
      setMessage(`백업 생성됨: ${backup.storageReference}`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "백업 요청 실패");
    }
  }

  return (
    <PermissionGuard roles={["OPERATOR", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <div className="section-heading">
          <h1>백업·복구 가이드</h1>
          <button type="button" onClick={runBackup}>
            백업 생성
          </button>
        </div>
        <div className="cms4-runbook">
          <p>1. PostgreSQL dump와 upload volume snapshot을 같은 변경 창에 생성합니다.</p>
          <p>2. 기존 PostgreSQL volume이 있으면 init script는 재실행되지 않으므로 migration 적용 여부를 확인합니다.</p>
          <p>3. 복구 후 문서 수, 첨부 수, checksum 샘플, 포털 접근 샘플, 검색 색인을 검증합니다.</p>
        </div>
        {message && <p className="inline-success">{message}</p>}
        {backups.loading && <LoadingState title="백업 이력 로딩" rows={4} />}
        {backups.error && <ErrorState title="백업 이력 오류" message={backups.error.message} />}
        {!backups.loading && (backups.data ?? []).length === 0 && <EmptyState title="백업 이력이 없습니다." message="백업을 생성하면 검증 이력이 표시됩니다." />}
        <div className="cms4-admin-table compact">
          {(backups.data ?? []).map((backup) => (
            <div className="cms4-admin-row" key={backup.id}>
              <span>{backup.type}</span>
              <span>{backup.status}</span>
              <span>{backup.storageReference}</span>
              <span>{formatCmsDate(backup.startedAt)}</span>
              <span>{backup.details}</span>
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
