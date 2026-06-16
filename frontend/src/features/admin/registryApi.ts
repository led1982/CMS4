import {
  apiRequest,
  BackupJob,
  DeploymentRecord,
  HealthCheckResponse,
  MigrationBatch,
  ProjectRegistryItem,
  SoftwareAsset,
  VulnerabilityFinding
} from "../../services/apiClient";

export function getHealth() {
  return apiRequest<HealthCheckResponse>("/api/ops/health");
}

export function listBackups() {
  return apiRequest<BackupJob[]>("/api/ops/backups");
}

export function runBackup(scope = "FULL") {
  return apiRequest<BackupJob>("/api/ops/backups", { method: "POST", body: JSON.stringify({ scope, reason: "운영자 수동 실행" }) });
}

export function listMigrations() {
  return apiRequest<MigrationBatch[]>("/api/ops/migrations");
}

export function runMigration() {
  return apiRequest<MigrationBatch>("/api/ops/migrations", {
    method: "POST",
    body: JSON.stringify({ sourceName: "manual-import.md", sourceFormat: "MARKDOWN_ARCHIVE", totalCount: 4 })
  });
}

export function listSoftwareAssets() {
  return apiRequest<SoftwareAsset[]>("/api/admin/software-assets");
}

export function createSoftwareAsset(payload: {
  name: string;
  version: string;
  assetType: string;
  licenseName: string;
  usageScope: string;
  reviewStatus: string;
  supportStatus?: string;
}) {
  return apiRequest<SoftwareAsset>("/api/admin/software-assets", { method: "POST", body: JSON.stringify(payload) });
}

export function addVulnerability(assetId: string, payload: {
  externalId: string;
  severity: string;
  impactScope: string;
  actionPlan: string;
  status: string;
  dueDate?: string;
}) {
  return apiRequest<VulnerabilityFinding>(`/api/admin/software-assets/${assetId}/vulnerabilities`, { method: "POST", body: JSON.stringify(payload) });
}

export function listDeploymentRecords() {
  return apiRequest<DeploymentRecord[]>("/api/admin/deployment-records");
}

export function createDeploymentRecord(payload: {
  environment: string;
  sourceCommit: string;
  buildNumber: string;
  artifactVersion: string;
  testResult: string;
  approvalStatus: string;
  rollbackAvailable: boolean;
}) {
  return apiRequest<DeploymentRecord>("/api/admin/deployment-records", { method: "POST", body: JSON.stringify(payload) });
}

export function listProjectRegistry(registryType: string) {
  return apiRequest<ProjectRegistryItem[]>(`/api/admin/project/${registryType}`);
}

export function createProjectRegistryItem(
  registryType: string,
  payload: {
    title: string;
    owner: string;
    status: string;
    startDate?: string;
    endDate?: string;
    progressPercent?: number;
    impactAnalysis?: string;
    reason?: string;
  }
) {
  return apiRequest<ProjectRegistryItem>(`/api/admin/project/${registryType}`, { method: "POST", body: JSON.stringify(payload) });
}
