import { FormEvent, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { getPortalFolders, searchPortal } from "../api/portalQueries";

export function PortalHomePage() {
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const folders = useCms4Resource(getPortalFolders, []);
  const recent = useCms4Resource(() => searchPortal("", "latest"), []);

  function onSubmit(event: FormEvent) {
    event.preventDefault();
    navigate(`/search?q=${encodeURIComponent(query)}`);
  }

  const folderNodes = Array.isArray(folders.data) ? folders.data : [];
  const recentDocs = recent.data?.results ?? [];

  return (
    <div className="cms4-portal-page">
      <section className="cms4-hero">
        <div>
          <span className="cms4-eyebrow">Portal Home</span>
          <h1>사내 지식 포털</h1>
          <p>게시된 문서, 공지, 업무 가이드를 검색하거나 폴더로 탐색하세요.</p>
        </div>
        <form className="cms4-hero-search" onSubmit={onSubmit} role="search">
          <label className="sr-only" htmlFor="portal-search">
            문서, 공지, 가이드 검색
          </label>
          <input id="portal-search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="문서, 공지, 가이드 검색..." />
          <button type="submit">문서 검색</button>
          <Link className="button-link secondary" to="/folders">
            폴더 탐색
          </Link>
        </form>
      </section>

      <div className="cms4-two-column">
        <section className="cms4-panel">
          <div className="section-heading">
            <h2>루트 폴더</h2>
            <Link to="/folders">전체 보기</Link>
          </div>
          {folders.loading && <LoadingState title="폴더를 불러오는 중" rows={4} />}
          {folders.error && <ErrorState title="폴더 로드 실패" message={folders.error.message} />}
          {!folders.loading && !folders.error && folderNodes.length === 0 && <EmptyState title="게시된 폴더가 없습니다." message="관리자가 폴더를 게시하면 여기에 표시됩니다." />}
          <div className="cms4-folder-grid">
            {folderNodes.map((node) => (
              <Link className="cms4-folder-card" to={`/folders/${node.folder.id}`} key={node.folder.id}>
                <strong>{node.folder.name}</strong>
                <span>{node.folder.description}</span>
                <small>{node.folder.documentCount} documents</small>
              </Link>
            ))}
          </div>
        </section>

        <section className="cms4-panel">
          <div className="section-heading">
            <h2>최근 / 중요 문서</h2>
            <Link to="/search?sort=latest">최근 공지 보기</Link>
          </div>
          {recent.loading && <LoadingState title="문서를 불러오는 중" rows={4} />}
          {recent.error && <ErrorState title="문서 로드 실패" message={recent.error.message} />}
          {!recent.loading && !recent.error && recentDocs.length === 0 && <EmptyState title="게시된 문서가 없습니다." message="문서가 발행되면 최근 목록에 표시됩니다." />}
          <div className="cms4-document-list">
            {recentDocs.slice(0, 5).map((document) => (
              <Link className="cms4-document-row" to={`/documents/${document.documentId}`} key={document.documentId}>
                <span>
                  <strong>{document.title}</strong>
                  <small>
                    {document.folderPath} · {formatCmsDate(document.publishedAt)}
                  </small>
                </span>
                {document.hasAttachments && <span className="cms4-badge">첨부</span>}
              </Link>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
