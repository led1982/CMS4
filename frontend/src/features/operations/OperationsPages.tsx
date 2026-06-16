import { useState } from "react";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import {
  createDeployment,
  createSoftwareAsset,
  getHealthDetail,
  listBackups,
  listDeployments,
  listMigrations,
  listSoftwareAssets,
  runBackup,
  runMigration
} from "./operationsApi";

export function HealthStatusPage() {
  const health = useApi(getHealthDetail, []);

  if (health.loading) return <LoadingPanel label="상태 정보를 불러오는 중" />;
  if (health.error) return <ErrorState error={health.error} />;

  return (
    <section>
      <div className="section-heading">
        <h1>Health Status</h1>
        <span className={`badge health-${health.data?.overallStatus.toLowerCase()}`}>{health.data?.overallStatus}</span>
      </div>
      <div className="metric-grid">
        {health.data?.components.map((component) => (
          <div key={component.name}>
            <span>{component.name}</span>
            <strong>{component.status}</strong>
            <small>{component.message}</small>
          </div>
        ))}
      </div>
    </section>
  );
}

export function BackupJobsPage() {
  const [refresh, setRefresh] = useState(0);
  const jobs = useApi(listBackups, [refresh]);

  async function submit() {
    await runBackup();
    setRefresh((value) => value + 1);
  }

  return (
    <section>
      <div className="section-heading">
        <h1>Backup Jobs</h1>
        <button type="button" onClick={submit}>백업 실행</button>
      </div>
      {jobs.loading && <LoadingPanel label="백업 이력을 불러오는 중" />}
      {jobs.error && <ErrorState error={jobs.error} />}
      <div className="table-list">
        {jobs.data?.map((job) => (
          <div className="table-row ops-row" key={job.id}>
            <span>{job.jobType}</span>
            <span className={`badge status-${job.status.toLowerCase().replace("_", "-")}`}>{job.status}</span>
            <span>{job.targetScope}</span>
            <span>{job.verificationResult ?? "-"}</span>
            <span>{formatDate(job.startedAt)}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

export function MigrationJobsPage() {
  const [refresh, setRefresh] = useState(0);
  const jobs = useApi(listMigrations, [refresh]);

  async function submit() {
    await runMigration();
    setRefresh((value) => value + 1);
  }

  return (
    <section>
      <div className="section-heading">
        <h1>Migration Jobs</h1>
        <button type="button" onClick={submit}>이관 실행</button>
      </div>
      {jobs.loading && <LoadingPanel label="이관 이력을 불러오는 중" />}
      {jobs.error && <ErrorState error={jobs.error} />}
      <div className="table-list">
        {jobs.data?.map((job) => (
          <div className="table-row ops-row" key={job.id}>
            <span>{job.sourceName}</span>
            <span>{job.targetEntity}</span>
            <span className={`badge status-${job.status.toLowerCase().replace("_", "-")}`}>{job.status}</span>
            <span>{job.successCount}/{job.totalCount}</span>
            <span>{job.errorSummary ?? "오류 없음"}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

export function SoftwareAssetsPage() {
  const [refresh, setRefresh] = useState(0);
  const assets = useApi(listSoftwareAssets, [refresh]);

  async function submit() {
    await createSoftwareAsset();
    setRefresh((value) => value + 1);
  }

  return (
    <section>
      <div className="section-heading">
        <h1>Software Assets</h1>
        <button type="button" onClick={submit}>자산 등록</button>
      </div>
      {assets.loading && <LoadingPanel label="소프트웨어 자산을 불러오는 중" />}
      {assets.error && <ErrorState error={assets.error} />}
      <div className="table-list">
        {assets.data?.map((asset) => (
          <div className="table-row ops-row" key={asset.id}>
            <span>{asset.name} {asset.version}</span>
            <span>{asset.license}</span>
            <span className={`badge status-${asset.reviewStatus.toLowerCase().replace("_", "-")}`}>{asset.reviewStatus}</span>
            <span>{asset.vulnerabilitySeverity}</span>
            <span>{asset.remediationPlan ?? "-"}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

export function DeploymentRecordsPage() {
  const [refresh, setRefresh] = useState(0);
  const deployments = useApi(listDeployments, [refresh]);

  async function submit() {
    await createDeployment();
    setRefresh((value) => value + 1);
  }

  return (
    <section>
      <div className="section-heading">
        <h1>Deployment Records</h1>
        <button type="button" onClick={submit}>배포 이력 등록</button>
      </div>
      {deployments.loading && <LoadingPanel label="배포 이력을 불러오는 중" />}
      {deployments.error && <ErrorState error={deployments.error} />}
      <div className="table-list">
        {deployments.data?.map((deployment) => (
          <div className="table-row ops-row" key={deployment.id}>
            <span>{deployment.artifactVersion}</span>
            <span>{deployment.targetEnvironment}</span>
            <span className={`badge status-${deployment.status.toLowerCase().replace("_", "-")}`}>{deployment.status}</span>
            <span>{deployment.buildNumber}</span>
            <span>{formatDate(deployment.deployedAt)}</span>
          </div>
        ))}
      </div>
    </section>
  );
}
