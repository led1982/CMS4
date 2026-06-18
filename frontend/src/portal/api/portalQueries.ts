import {
  cms4Request,
  DocumentDetail,
  FolderChildrenResponse,
  FolderNode,
  SearchResponse
} from "../../shared/api/client";

export function getPortalFolders() {
  return cms4Request<FolderNode[]>("/api/portal/folders").then((value) => (Array.isArray(value) ? value : []));
}

export function getFolderChildren(folderId: string) {
  return cms4Request<FolderChildrenResponse>(`/api/portal/folders/${encodeURIComponent(folderId)}/children`);
}

export function getPortalDocument(documentId: string) {
  return cms4Request<DocumentDetail>(`/api/portal/documents/${encodeURIComponent(documentId)}`);
}

export function searchPortal(query: string, sort = "relevance") {
  const params = new URLSearchParams({ q: query, sort });
  return cms4Request<SearchResponse>(`/api/portal/search?${params.toString()}`).then((value) => ({
    ...value,
    results: Array.isArray(value.results) ? value.results : []
  }));
}
