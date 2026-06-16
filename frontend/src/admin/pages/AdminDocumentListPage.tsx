import { Link } from "react-router-dom";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getAdminDocuments } from "../api/adminContentQueries";
import { DocumentStatusActions } from "../components/DocumentStatusActions";

export function AdminDocumentListPage() {
  const documents = useCms4Resource(getAdminDocuments, []);
  const items = documents.data ?? [];

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "OPERATOR", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <div className="section-heading">
          <h1>문서 목록</h1>
          <Link className="button-link" to="/admin/documents/new">
            새 문서
          </Link>
        </div>
        <div className="cms4-filter-bar">
          <input placeholder="Keyword" aria-label="Keyword filter" />
          <select aria-label="Status filter">
            <option>All statuses</option>
            <option>DRAFT</option>
            <option>PUBLISHED</option>
            <option>UNPUBLISHED</option>
          </select>
          <select aria-label="Attachment filter">
            <option>All attachments</option>
            <option>Has attachments</option>
            <option>No attachments</option>
          </select>
        </div>
        {documents.loading && <LoadingState title="문서 로딩" rows={8} />}
        {documents.error && <ErrorState title="문서 오류" message={documents.error.message} />}
        {!documents.loading && items.length === 0 && <EmptyState title="문서가 없습니다." message="새 문서를 작성하거나 PDF를 임포트하세요." />}
        <div className="cms4-admin-table">
          <div className="cms4-admin-row header">
            <span>Title</span>
            <span>Status</span>
            <span>Published</span>
            <span>Attachments</span>
            <span>Updated</span>
            <span>Author</span>
            <span>Actions</span>
          </div>
          {items.map((document) => (
            <div className="cms4-admin-row" key={document.id}>
              <Link to={`/admin/documents/${document.id}/edit`}>{document.title}</Link>
              <span className={`cms4-badge status-${document.status.toLowerCase()}`}>{document.status}</span>
              <span>{document.published ? "게시" : "비게시"}</span>
              <span>{document.hasAttachments ? "있음" : "없음"}</span>
              <span>{formatCmsDate(document.updatedAt)}</span>
              <span>{document.author}</span>
              <DocumentStatusActions document={document} />
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
