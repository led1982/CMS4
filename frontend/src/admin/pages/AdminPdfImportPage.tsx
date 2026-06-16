import { FormEvent, useState } from "react";
import { useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { getAdminFolders, getPdfImportJobs, importPdf } from "../api/adminContentQueries";

export function AdminPdfImportPage() {
  const folders = useCms4Resource(getAdminFolders, []);
  const jobs = useCms4Resource(getPdfImportJobs, []);
  const [folderId, setFolderId] = useState("");
  const [file, setFile] = useState<File | null>(null);
  const [message, setMessage] = useState("");

  async function submit(event: FormEvent) {
    event.preventDefault();
    if (!folderId || !file) {
      setMessage("PDF와 대상 폴더를 선택하세요.");
      return;
    }
    try {
      const job = await importPdf(folderId, file);
      setMessage(`${job.status}: ${job.message}`);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "PDF 임포트 실패");
    }
  }

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <h1>PDF 임포트</h1>
        <form className="cms4-upload-box" onSubmit={submit}>
          <p>PDF 파일은 단일 10MB, 요청 전체 20MB 이하만 허용됩니다. OCR은 MVP에서 제외되어 이미지 기반 PDF는 실패 사유로 안내됩니다.</p>
          <select value={folderId} onChange={(event) => setFolderId(event.target.value)} required>
            <option value="">대상 폴더 선택</option>
            {(folders.data ?? []).map((node) => (
              <option value={node.folder.id} key={node.folder.id}>
                {node.folder.path}
              </option>
            ))}
          </select>
          <input type="file" accept="application/pdf" onChange={(event) => setFile(event.target.files?.[0] ?? null)} />
          <button type="submit">임포트</button>
        </form>
        {message && <p className="inline-success">{message}</p>}
        {jobs.loading && <LoadingState title="작업 이력 로딩" rows={4} />}
        {jobs.error && <ErrorState title="작업 이력 오류" message={jobs.error.message} />}
        <div className="cms4-admin-table compact">
          {(jobs.data ?? []).map((job) => (
            <div className="cms4-admin-row" key={job.id}>
              <span>{job.filename}</span>
              <span className={`cms4-badge status-${job.status.toLowerCase()}`}>{job.status}</span>
              <span>{job.documentId ?? "-"}</span>
              <span>{job.message}</span>
            </div>
          ))}
        </div>
      </section>
    </PermissionGuard>
  );
}
