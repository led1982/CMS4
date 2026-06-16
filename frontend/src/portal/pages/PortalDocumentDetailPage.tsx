import { Link, useParams } from "react-router-dom";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { AttachmentDownloadList } from "../components/AttachmentDownloadList";
import { MarkdownViewer } from "../components/MarkdownViewer";
import { getPortalDocument } from "../api/portalQueries";

export function PortalDocumentDetailPage() {
  const { documentId = "" } = useParams();
  const document = useCms4Resource(() => getPortalDocument(documentId), [documentId]);

  if (document.loading) {
    return <LoadingState title="문서 상세를 불러오는 중" rows={8} />;
  }

  if (document.error || !document.data) {
    return <ErrorState title="문서를 열람할 수 없습니다." message={document.error?.message ?? "문서가 없거나 게시되지 않았습니다."} action={<Link to="/folders">폴더로 이동</Link>} />;
  }

  return (
    <article className="cms4-panel">
      <div className="cms4-breadcrumb">
        <Link to="/">홈</Link>
        <Link to={`/folders/${document.data.folderId}`}>{document.data.folderPath}</Link>
      </div>
      <header className="cms4-document-header">
        <span className="cms4-badge status-published">PUBLISHED</span>
        <h1>{document.data.title}</h1>
        <p>{document.data.summary}</p>
        <small>
          작성자 {document.data.author} · 게시일 {formatCmsDate(document.data.publishedAt)} · 수정일 {formatCmsDate(document.data.updatedAt)} · 첨부 {document.data.attachments.length}개
        </small>
      </header>
      <MarkdownViewer markdown={document.data.bodyMarkdown} tableOfContents={document.data.tableOfContents} />
      <section className="cms4-attachments">
        <h2>첨부파일</h2>
        <AttachmentDownloadList attachments={document.data.attachments} />
      </section>
    </article>
  );
}
