import {
  AttachmentSummary,
  AuditLog,
  BackupHistoryResponse,
  cms4Request,
  DocumentDetail,
  DocumentSummary,
  FolderNode,
  FolderSummary,
  PdfImportJob,
  SystemHealthResponse,
  SystemSettingResponse
} from "../../shared/api/client";

export function getAdminFolders() {
  return cms4Request<FolderNode[]>("/api/admin/folders").then((value) => (Array.isArray(value) ? value : []));
}

export function createAdminFolder(input: { parentId?: string; name: string; description?: string; published?: boolean }) {
  return cms4Request<FolderSummary>("/api/admin/folders", { method: "POST", body: JSON.stringify(input) });
}

export function getAdminDocuments() {
  return cms4Request<DocumentSummary[]>("/api/admin/documents").then((value) => (Array.isArray(value) ? value : []));
}

export function getAdminDocument(documentId: string) {
  return cms4Request<DocumentDetail>(`/api/admin/documents/${encodeURIComponent(documentId)}`);
}

export function createAdminDocument(input: { folderId: string; title: string; summary?: string; bodyMarkdown: string }) {
  return cms4Request<DocumentSummary>("/api/admin/documents", { method: "POST", body: JSON.stringify(input) });
}

export function updateAdminDocument(documentId: string, input: { title: string; summary?: string; bodyMarkdown: string; changeNote?: string }) {
  return cms4Request<DocumentSummary>(`/api/admin/documents/${encodeURIComponent(documentId)}`, { method: "PATCH", body: JSON.stringify(input) });
}

export function publishAdminDocument(documentId: string) {
  return cms4Request<DocumentSummary>(`/api/admin/documents/${encodeURIComponent(documentId)}/publish`, { method: "POST", body: JSON.stringify({ reason: "Published from admin UI" }) });
}

export function unpublishAdminDocument(documentId: string) {
  return cms4Request<DocumentSummary>(`/api/admin/documents/${encodeURIComponent(documentId)}/unpublish`, { method: "POST", body: JSON.stringify({ reason: "Unpublished from admin UI" }) });
}

export function getAdminAttachments(documentId?: string) {
  const path = documentId ? `/api/admin/documents/${encodeURIComponent(documentId)}/attachments` : "/api/admin/attachments";
  return cms4Request<AttachmentSummary[]>(path).then((value) => (Array.isArray(value) ? value : []));
}

export function uploadAttachment(documentId: string, file: File) {
  const formData = new FormData();
  formData.append("file", file);
  return cms4Request<AttachmentSummary>(`/api/admin/documents/${encodeURIComponent(documentId)}/attachments`, { method: "POST", body: formData });
}

export function getPdfImportJobs() {
  return cms4Request<PdfImportJob[]>("/api/admin/pdf-imports").then((value) => (Array.isArray(value) ? value : []));
}

export function importPdf(folderId: string, file: File) {
  const formData = new FormData();
  formData.append("folderId", folderId);
  formData.append("file", file);
  return cms4Request<PdfImportJob>("/api/admin/pdf-imports", { method: "POST", body: formData });
}

export function getSystemHealth() {
  return cms4Request<SystemHealthResponse>("/api/admin/system/health");
}

export function getSystemSettings() {
  return cms4Request<SystemSettingResponse[]>("/api/admin/settings").then((value) => (Array.isArray(value) ? value : []));
}

export function getBackups() {
  return cms4Request<BackupHistoryResponse[]>("/api/admin/backups").then((value) => (Array.isArray(value) ? value : []));
}

export function createBackup() {
  return cms4Request<BackupHistoryResponse>("/api/admin/backups", { method: "POST", body: JSON.stringify({ type: "FULL" }) });
}

export function getAuditLogs() {
  return cms4Request<AuditLog[]>("/api/admin/audit-logs").then((value) => (Array.isArray(value) ? value : []));
}
