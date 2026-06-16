import {
  BackupJob,
  contractData,
  DeploymentRecord,
  HealthDetail,
  MigrationJob,
  SoftwareAsset
} from "../../services/apiClient";

export function getHealthDetail() {
  return contractData<HealthDetail>("/api/admin/health/detail");
}

export function listBackups() {
  return contractData<BackupJob[]>("/api/admin/backups");
}

export function runBackup(targetScope = "DATABASE_AND_FILE_STORAGE") {
  return contractData<BackupJob>("/api/admin/backups", { method: "POST", body: JSON.stringify({ targetScope, reason: "수동 백업" }) });
}

export function listMigrations() {
  return contractData<MigrationJob[]>("/api/admin/migrations");
}

export function runMigration() {
  return contractData<MigrationJob>("/api/admin/migrations", {
    method: "POST",
    body: JSON.stringify({ sourceName: "manual-import", sourceFormat: "CSV", targetEntity: "DOCUMENT", totalCount: 12, failureCount: 0, duplicateCount: 1 })
  });
}

export function listSoftwareAssets() {
  return contractData<SoftwareAsset[]>("/api/admin/software-assets");
}

export function createSoftwareAsset() {
  return contractData<SoftwareAsset>("/api/admin/software-assets", {
    method: "POST",
    body: JSON.stringify({ name: "신규 라이브러리", version: "1.0.0", license: "MIT", usageScope: "검토 대상", supportType: "OPEN_SOURCE" })
  });
}

export function listDeployments() {
  return contractData<DeploymentRecord[]>("/api/admin/deployments");
}

export function createDeployment() {
  return contractData<DeploymentRecord>("/api/admin/deployments", {
    method: "POST",
    body: JSON.stringify({
      sourceCommit: "preview",
      buildNumber: `build-${Date.now()}`,
      artifactVersion: "0.1.0",
      targetEnvironment: "DEV",
      approvedBy: "operator",
      rollbackAvailable: true
    })
  });
}
