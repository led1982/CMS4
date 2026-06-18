import { Link, useParams } from "react-router-dom";
import { FolderNode, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { getFolderChildren, getPortalFolders } from "../api/portalQueries";

export function PortalFolderTreePage() {
  const { folderId } = useParams();
  const folders = useCms4Resource(getPortalFolders, []);
  const selectedId = folderId ?? folders.data?.[0]?.folder.id;
  const children = useCms4Resource(() => (selectedId ? getFolderChildren(selectedId) : Promise.resolve(null)), [selectedId]);
  const rootNodes = Array.isArray(folders.data) ? folders.data : [];

  return (
    <div className="cms4-split-page">
      <aside className="cms4-tree-panel">
        <h1>폴더 탐색</h1>
        {folders.loading && <LoadingState title="폴더 트리 로딩" rows={5} />}
        {folders.error && <ErrorState title="폴더 트리 오류" message={folders.error.message} />}
        <nav className="cms4-folder-tree" aria-label="Portal folder tree">
          {rootNodes.map((node) => (
            <FolderBranch node={node} key={node.folder.id} selectedId={selectedId} />
          ))}
        </nav>
      </aside>

      <section className="cms4-panel cms4-main-panel">
        {children.loading && <LoadingState title="선택 폴더 로딩" rows={6} />}
        {children.error && <ErrorState title="선택 폴더 오류" message={children.error.message} />}
        {children.data && (
          <>
            <div className="cms4-breadcrumb">
              <Link to="/">홈</Link>
              {children.data.breadcrumb.map((folder) => (
                <Link to={`/folders/${folder.id}`} key={folder.id}>
                  {folder.name}
                </Link>
              ))}
            </div>
            <div className="section-heading">
              <div>
                <h2>{children.data.folder.name}</h2>
                <p>{children.data.folder.description}</p>
              </div>
            </div>
            {children.data.childFolders.length === 0 && children.data.documents.length === 0 && (
              <EmptyState title="게시된 문서가 없습니다." message="상위 폴더로 이동하거나 검색어로 찾아보세요." action={<Link to="/search">검색으로 이동</Link>} />
            )}
            <div className="cms4-folder-grid">
              {children.data.childFolders.map((folder) => (
                <Link className="cms4-folder-card" to={`/folders/${folder.id}`} key={folder.id}>
                  <strong>{folder.name}</strong>
                  <span>{folder.description}</span>
                  <small>{folder.documentCount} documents</small>
                </Link>
              ))}
            </div>
            <div className="cms4-document-list">
              {children.data.documents.map((document) => (
                <Link className="cms4-document-row" to={`/documents/${document.id}`} key={document.id}>
                  <span>
                    <strong>{document.title}</strong>
                    <small>{document.summary}</small>
                  </span>
                  {document.hasAttachments && <span className="cms4-badge">첨부</span>}
                </Link>
              ))}
            </div>
          </>
        )}
      </section>
    </div>
  );
}

function FolderBranch({ node, selectedId }: { node: FolderNode; selectedId?: string }) {
  return (
    <div>
      <Link className={node.folder.id === selectedId ? "active" : ""} to={`/folders/${node.folder.id}`}>
        {node.folder.name}
      </Link>
      {node.children.length > 0 && (
        <div className="cms4-tree-children">
          {node.children.map((child) => (
            <FolderBranch node={child} selectedId={selectedId} key={child.folder.id} />
          ))}
        </div>
      )}
    </div>
  );
}
