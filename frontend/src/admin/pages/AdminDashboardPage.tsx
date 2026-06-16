import { Link } from "react-router-dom";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getAdminDocuments, getPdfImportJobs, getSystemHealth } from "../api/adminContentQueries";
import { SearchIndexStatusCard } from "../components/SearchIndexStatusCard";

export function AdminDashboardPage() {
  const documents = useCms4Resource(getAdminDocuments, []);
  const jobs = useCms4Resource(getPdfImportJobs, []);
  const health = useCms4Resource(getSystemHealth, []);
  const items = documents.data ?? [];
  const failedJobs = (jobs.data ?? []).filter((job) => job.status === "FAILED");

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "OPERATOR", "SUPER_ADMIN"]}>
      <section className="cms4-admin-page">
        <div className="section-heading">
          <div>
            <span className="cms4-eyebrow">Admin CMS</span>
            <h1>콘텐츠 관리 대시보드</h1>
          </div>
          <Link className="button-link" to="/admin/documents/new">
            새 문서
          </Link>
        </div>
        {documents.loading && <LoadingState title="대시보드 로딩" rows={4} />}
        {documents.error && <ErrorState title="대시보드 오류" message={documents.error.message} />}
        <div className="cms4-metric-strip">
          {["DRAFT", "PUBLISHED", "UNPUBLISHED", "DELETED"].map((status) => (
            <div className="cms4-metric-card" key={status}>
              <span>{status}</span>
              <strong>{items.filter((document) => document.status === status).length}</strong>
              <small>문서 상태</small>
            </div>
          ))}
          <div className="cms4-metric-card">
            <span>PDF failures</span>
            <strong>{failedJobs.length}</strong>
            <small>최근 실패한 임포트</small>
          </div>
          <SearchIndexStatusCard health={health.data} />
        </div>
        <section className="cms4-panel">
          <h2>최근 변경</h2>
          <div className="cms4-admin-table">
            <div className="cms4-admin-row header">
              <span>Title</span>
              <span>Status</span>
              <span>Attachments</span>
              <span>Updated</span>
              <span>Author</span>
            </div>
            {items.slice(0, 8).map((document) => (
              <Link className="cms4-admin-row" to={`/admin/documents/${document.id}/edit`} key={document.id}>
                <span>{document.title}</span>
                <span className={`cms4-badge status-${document.status.toLowerCase()}`}>{document.status}</span>
                <span>{document.hasAttachments ? "있음" : "없음"}</span>
                <span>{formatCmsDate(document.updatedAt)}</span>
                <span>{document.author}</span>
              </Link>
            ))}
          </div>
        </section>
      </section>
    </PermissionGuard>
  );
}
