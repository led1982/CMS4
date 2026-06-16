import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { PriorityBadge, StatusBadge } from "../../components/StatusBadge";
import { formatDate, useApi } from "../../services/apiClient";
import { AcknowledgementPanel } from "./AcknowledgementPanel";
import { getAttachmentDownload, getContent } from "./portalApi";
import { renderSafeMarkdown } from "../../utils/safeMarkdown";

export function ContentDetail() {
  const { contentId = "" } = useParams();
  const [refresh, setRefresh] = useState(0);
  const { data, error, loading } = useApi(() => getContent(contentId), [contentId, refresh]);

  if (loading) return <LoadingPanel label="문서를 불러오는 중" />;
  if (error) return <ErrorState error={error} />;
  if (!data) return <EmptyState title="문서를 사용할 수 없습니다" />;

  const content = data;
  const html = renderSafeMarkdown(content.body);

  async function downloadAttachment(attachmentId: string) {
    const download = await getAttachmentDownload(content.id, attachmentId);
    window.location.assign(download.downloadUrl);
  }

  return (
    <article className="content-detail">
      <header className="detail-header">
        <div>
          <Link to="/search">검색 결과</Link>
          <h1>{content.title}</h1>
          <p>{content.summary}</p>
          <div className="meta-line">
            <StatusBadge status={content.status} />
            <PriorityBadge priority={content.priority} />
            <span>{content.category.name}</span>
            <span>수정 {formatDate(content.updatedAt)}</span>
          </div>
        </div>
      </header>

      <AcknowledgementPanel content={content} onAcknowledged={() => setRefresh((value) => value + 1)} />

      <section className="markdown-body" dangerouslySetInnerHTML={{ __html: html }} />

      <section>
        <h2>첨부파일</h2>
        {content.attachments.length === 0 ? (
          <EmptyState title="첨부파일이 없습니다" />
        ) : (
          <div className="table-list">
            {content.attachments.map((attachment) => (
              <button className="table-row as-button" key={attachment.id} onClick={() => downloadAttachment(attachment.id)}>
                <span>{attachment.fileName}</span>
                <span>{attachment.mimeType}</span>
                <span>{Math.round(attachment.sizeBytes / 1024)} KB</span>
                <span>{attachment.validationStatus}</span>
              </button>
            ))}
          </div>
        )}
      </section>
    </article>
  );
}
