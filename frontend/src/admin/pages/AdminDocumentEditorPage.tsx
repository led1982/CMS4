import { FormEvent, useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";
import { createAdminDocument, getAdminDocument, getAdminFolders, updateAdminDocument } from "../api/adminContentQueries";
import { MarkdownEditor } from "../components/MarkdownEditor";

export function AdminDocumentEditorPage() {
  const { documentId } = useParams();
  const navigate = useNavigate();
  const isNew = !documentId || documentId === "new";
  const folders = useCms4Resource(getAdminFolders, []);
  const document = useCms4Resource(() => (isNew ? Promise.resolve(null) : getAdminDocument(documentId ?? "")), [documentId]);
  const firstFolderId = useMemo(() => folders.data?.[0]?.folder.id ?? "", [folders.data]);
  const [title, setTitle] = useState("");
  const [summary, setSummary] = useState("");
  const [folderId, setFolderId] = useState("");
  const [body, setBody] = useState("# 새 문서\n\n본문을 입력하세요.");
  const [message, setMessage] = useState("");

  useEffect(() => {
    if (document.data) {
      setTitle(document.data.title);
      setSummary(document.data.summary ?? "");
      setFolderId(document.data.folderId);
      setBody(document.data.bodyMarkdown);
    } else if (firstFolderId && !folderId) {
      setFolderId(firstFolderId);
    }
  }, [document.data, firstFolderId, folderId]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setMessage("");
    if (!title.trim() || !body.trim() || !folderId) {
      setMessage("제목, 본문, 폴더는 필수입니다.");
      return;
    }
    try {
      const saved = isNew
        ? await createAdminDocument({ folderId, title, summary, bodyMarkdown: body })
        : await updateAdminDocument(documentId ?? "", { title, summary, bodyMarkdown: body, changeNote: "Saved from editor" });
      setMessage("저장되었습니다.");
      if (isNew) {
        navigate(`/admin/documents/${saved.id}/edit`);
      }
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "저장 실패");
    }
  }

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "SUPER_ADMIN"]}>
      <section className="cms4-panel">
        <div className="section-heading">
          <h1>마크다운 문서 편집</h1>
          {!isNew && document.data && <span className={`cms4-badge status-${document.data.status.toLowerCase()}`}>{document.data.status}</span>}
        </div>
        {(folders.loading || document.loading) && <LoadingState title="편집기 로딩" rows={4} />}
        {(folders.error || document.error) && <ErrorState title="편집기 오류" message={folders.error?.message ?? document.error?.message} />}
        <form className="cms4-form-stack" onSubmit={submit}>
          <div className="cms4-editor-meta">
            <label>
              제목
              <input value={title} onChange={(event) => setTitle(event.target.value)} required maxLength={200} />
            </label>
            <label>
              폴더
              <select value={folderId} onChange={(event) => setFolderId(event.target.value)} required>
                <option value="">폴더 선택</option>
                {(folders.data ?? []).map((node) => (
                  <option value={node.folder.id} key={node.folder.id}>
                    {node.folder.path}
                  </option>
                ))}
              </select>
            </label>
            <label>
              요약
              <input value={summary} onChange={(event) => setSummary(event.target.value)} maxLength={500} />
            </label>
          </div>
          <MarkdownEditor value={body} onChange={setBody} />
          <div className="cms4-row-actions">
            <button type="submit">저장</button>
            <span>{message}</span>
          </div>
        </form>
      </section>
    </PermissionGuard>
  );
}
