import { FormEvent, useState } from "react";
import { formatCmsDate, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getAdminAttachments, getAdminDocuments, uploadAttachment } from "../api/adminContentQueries";

export function AdminAttachmentManagementPage() {
  const documents = useCms4Resource(getAdminDocuments, []);
  const attachments = useCms4Resource(() => getAdminAttachments(), []);
  const [documentId, setDocumentId] = useState("");
  const [file, setFile] = useState<File | null>(null);
  const [message, setMessage] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (!documentId || !file) {
      setMessage("문서와 파일을 선택하세요.");
      return;
    }
    try {
      await uploadAttachment(documentId, file);
      setMessage("첨부파일이 업로드되었습니다.");
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "업로드 실패");
    }
  }

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <h1>첨부파일 관리</h1>
        <form className="cms4-filter-bar" onSubmit={submit}>
          <select value={documentId} onChange={(event) => setDocumentId(event.target.value)} required>
            <option value="">문서 선택</option>
            {(documents.data ?? []).map((document) => (
              <option value={document.id} key={document.id}>
                {document.title}
              </option>
            ))}
          </select>
          <input type="file" onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
          <button type="submit">업로드</button>
        </form>
        <p className="cms4-muted">단일 파일 10MB, 요청 전체 20MB 초과 시 413 오류가 표시됩니다.</p>
        {message && <p>{message}</p>}
        {attachments.loading && <LoadingState title="첨부파일 로딩" rows={5} />}
        {attachments.error && <ErrorState title="첨부파일 오류" message={attachments.error.message} />}
        {!attachments.loading && (attachments.data ?? []).length === 0 && <EmptyState title="첨부파일이 없습니다." message="문서에 파일을 연결하면 여기에 표시됩니다." />}
        <div className="cms4-admin-table">
          {(attachments.data ?? []).map((attachment) => (
            <div className="cms4-admin-row" key={attachment.id}>
              <span>{attachment.originalFilename}</span>
              <span>{attachment.mimeType}</span>
              <span>{Math.ceil(attachment.fileSizeBytes / 1024)} KB</span>
              <span>{formatCmsDate(attachment.uploadedAt)}</span>
              <span>{attachment.uploadedBy}</span>
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
