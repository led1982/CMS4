import { AttachmentSummary, formatCmsDate } from "../../shared/api/client";

export function AttachmentDownloadList({ attachments }: { attachments: AttachmentSummary[] }) {
  if (attachments.length === 0) {
    return <p className="cms4-muted">첨부파일이 없습니다.</p>;
  }

  return (
    <div className="cms4-attachment-list">
      {attachments.map((attachment) => (
        <a className="cms4-attachment-row" href={`/api/portal/attachments/${attachment.id}/download`} key={attachment.id}>
          <span>
            <strong>{attachment.originalFilename}</strong>
            <small>
              {Math.ceil(attachment.fileSizeBytes / 1024)} KB · {attachment.mimeType} · {formatCmsDate(attachment.uploadedAt)}
            </small>
          </span>
          <span className="cms4-link-command">다운로드</span>
        </a>
      ))}
    </div>
  );
}
