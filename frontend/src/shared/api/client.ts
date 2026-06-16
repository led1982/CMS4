import { useEffect, useState } from "react";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "";

export type DocumentStatus = "DRAFT" | "PUBLISHED" | "UNPUBLISHED" | "DELETED";
export type JobStatus = "PENDING" | "RUNNING" | "SUCCEEDED" | "FAILED" | "CANCELLED";
export type RoleCode = "USER" | "CONTENT_MANAGER" | "OPERATOR" | "SUPER_ADMIN";

export interface ApiErrorPayload {
  code: string;
  message: string;
  fieldErrors?: Array<{ field: string; message: string }>;
  traceId?: string;
}

export class Cms4ApiError extends Error {
  status: number;
  payload: ApiErrorPayload;

  constructor(status: number, payload: ApiErrorPayload) {
    super(payload.message);
    this.status = status;
    this.payload = payload;
  }
}

export interface FolderSummary {
  id: string;
  parentId?: string | null;
  name: string;
  slug: string;
  description?: string;
  path: string;
  depth: number;
  sortOrder: number;
  published: boolean;
  documentCount: number;
}

export interface FolderNode {
  folder: FolderSummary;
  children: FolderNode[];
}

export interface AttachmentSummary {
  id: string;
  documentId: string;
  originalFilename: string;
  mimeType: string;
  fileSizeBytes: number;
  uploadedAt: string;
  uploadedBy: string;
}

export interface DocumentSummary {
  id: string;
  folderId: string;
  folderPath: string;
  title: string;
  slug: string;
  summary?: string;
  status: DocumentStatus;
  published: boolean;
  hasAttachments: boolean;
  sortOrder: number;
  author: string;
  updatedAt: string;
  publishedAt?: string;
}

export interface TocItem {
  id: string;
  title: string;
  level: number;
}

export interface DocumentDetail extends DocumentSummary {
  bodyMarkdown: string;
  bodyHtml: string;
  tableOfContents: TocItem[];
  createdAt: string;
  attachments: AttachmentSummary[];
}

export interface FolderChildrenResponse {
  folder: FolderSummary;
  childFolders: FolderSummary[];
  documents: DocumentSummary[];
  breadcrumb: FolderSummary[];
}

export interface SearchResult {
  documentId: string;
  title: string;
  snippet: string;
  folderPath: string;
  author: string;
  hasAttachments: boolean;
  updatedAt: string;
  publishedAt?: string;
  score: number;
}

export interface SearchResponse {
  query: string;
  sort: string;
  total: number;
  results: SearchResult[];
}

export interface PdfImportJob {
  id: string;
  filename: string;
  status: JobStatus;
  documentId?: string;
  message: string;
  createdAt: string;
  finishedAt?: string;
}

export interface SystemHealthResponse {
  api: string;
  database: string;
  fileStorage: string;
  searchIndex: string;
  recentErrors: string;
  checkedAt: string;
}

export interface SystemSettingResponse {
  key: string;
  value: string;
  secret: boolean;
  updatedAt: string;
  updatedBy: string;
}

export interface BackupHistoryResponse {
  id: string;
  type: string;
  status: string;
  storageReference: string;
  details: string;
  startedAt: string;
  finishedAt?: string;
}

export interface AuditLog {
  id: string;
  actor: string;
  action: string;
  targetType: string;
  targetId: string;
  result: string;
  summary: string;
  details: Record<string, unknown>;
  occurredAt: string;
}

export function getCms4Persona() {
  return localStorage.getItem("cms4.persona") ?? localStorage.getItem("cms.persona") ?? "employee";
}

export function personaRoles(persona = getCms4Persona()): RoleCode[] {
  switch (persona) {
    case "content-manager":
    case "manager":
    case "author":
    case "editor":
      return ["USER", "CONTENT_MANAGER"];
    case "operator":
      return ["USER", "OPERATOR"];
    case "admin":
    case "super-admin":
    case "superadmin":
      return ["USER", "CONTENT_MANAGER", "OPERATOR", "SUPER_ADMIN"];
    default:
      return ["USER"];
  }
}

export function hasAnyRole(expected: RoleCode[], persona = getCms4Persona()) {
  const roles = personaRoles(persona);
  return expected.some((role) => roles.includes(role));
}

export async function cms4Request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  if (!(options.body instanceof FormData) && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }
  headers.set("X-CMS-User", getCms4Persona());

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers
  });

  if (!response.ok) {
    let payload: ApiErrorPayload = { code: "HTTP_ERROR", message: `Request failed with status ${response.status}` };
    try {
      payload = await response.json();
    } catch {
      payload.message = response.statusText || payload.message;
    }
    throw new Cms4ApiError(response.status, payload);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export function useCms4Resource<T>(loader: () => Promise<T>, deps: unknown[]) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<Error | Cms4ApiError | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    loader()
      .then((value) => {
        if (!cancelled) {
          setData(value);
        }
      })
      .catch((reason: Error) => {
        if (!cancelled) {
          setError(reason);
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false);
        }
      });
    return () => {
      cancelled = true;
    };
    // The caller owns refresh dependencies.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, deps);

  return { data, error, loading };
}

export function formatCmsDate(value?: string) {
  if (!value) {
    return "-";
  }
  return new Intl.DateTimeFormat(undefined, { dateStyle: "medium", timeStyle: "short" }).format(new Date(value));
}
