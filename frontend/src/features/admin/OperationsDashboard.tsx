import { useState } from "react";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { getHealth, listBackups, listMigrations, runBackup, runMigration } from "./registryApi";

export function OperationsDashboard() {
  const [refreshKey, setRefreshKey] = useState(0);
  const health = useApi(getHealth, [refreshKey]);
  const backups = useApi(listBackups, [refreshKey]);
  const migrations = useApi(listMigrations, [refreshKey]);
  const error = health.error ?? backups.error ?? migrations.error;
  const loading = health.loading || backups.loading || migrations.loading;

  async function executeBackup() {
    await runBackup("FULL");
    setRefreshKey((value) => value + 1);
  }

  async function executeMigration() {
    await runMigration();
    setRefreshKey((value) => value + 1);
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <div className="section-heading">
          <h1>운영 점검</h1>
          <div className="button-group">
            <button type="button" className="secondary" onClick={() => setRefreshKey((value) => value + 1)}>
              새로고침
            </button>
            <button type="button" onClick={executeBackup}>
              수동 백업
            </button>
            <button type="button" className="secondary" onClick={executeMigration}>
              이관 실행
            </button>
          </div>
        </div>
        {loading && <LoadingPanel label="운영 데이터를 불러오는 중" />}
        {error && <ErrorState error={error} />}
        <div className="metric-grid">
          <div>
            <span>전체 상태</span>
            <strong>{health.data?.status ?? "-"}</strong>
            <small>{formatDate(health.data?.checkedAt)}</small>
          </div>
          <div>
            <span>백업 건수</span>
            <strong>{backups.data?.length ?? 0}</strong>
            <small>{backups.data?.[0]?.scope ?? "FULL"}</small>
          </div>
          <div>
            <span>이관 배치</span>
            <strong>{migrations.data?.length ?? 0}</strong>
            <small>{migrations.data?.[0]?.status ?? "-"}</small>
          </div>
        </div>
        <div className="page-grid">
          <section>
            <h2>헬스 체크</h2>
            <div className="table-list">
              {health.data?.components.map((component) => (
                <div className="table-row compact-row" key={component.name}>
                  <span>{component.name}</span>
                  <span className={`badge health-${component.status.toLowerCase()}`}>{component.status}</span>
                  <span>{component.message}</span>
                </div>
              ))}
            </div>
          </section>
          <section>
            <h2>백업·복구</h2>
            <div className="table-list">
              {backups.data?.slice(0, 6).map((job) => (
                <div className="table-row compact-row" key={job.id}>
                  <span>{job.jobType}</span>
                  <span>{job.status}</span>
                  <span>{job.consistencyResult}</span>
                  <span>{formatDate(job.startedAt)}</span>
                </div>
              ))}
            </div>
          </section>
          <section className="section-full">
            <h2>이관 결과</h2>
            <div className="table-list">
              {migrations.data?.map((batch) => (
                <div className="table-row" key={batch.id}>
                  <span>{batch.sourceName}</span>
                  <span>{batch.status}</span>
                  <span>
                    성공 {batch.successCount} / 실패 {batch.failureCount}
                  </span>
                  <span>{batch.validationSummary}</span>
                </div>
              ))}
            </div>
          </section>
        </div>
      </section>
    </div>
  );
}
