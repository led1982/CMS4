import { useState } from "react";
import { DocumentSummary } from "../../shared/api/client";
import { publishAdminDocument, unpublishAdminDocument } from "../api/adminContentQueries";

export function DocumentStatusActions({ document, onChanged }: { document: DocumentSummary; onChanged?: (document: DocumentSummary) => void }) {
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  async function run(action: "publish" | "unpublish") {
    setBusy(true);
    setMessage("");
    try {
      const updated = action === "publish" ? await publishAdminDocument(document.id) : await unpublishAdminDocument(document.id);
      setMessage(`${updated.status} 저장됨`);
      onChanged?.(updated);
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "상태 변경 실패");
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="cms4-row-actions">
      {document.status !== "PUBLISHED" ? (
        <button type="button" onClick={() => run("publish")} disabled={busy}>
          발행
        </button>
      ) : (
        <button type="button" className="secondary" onClick={() => run("unpublish")} disabled={busy}>
          게시중단
        </button>
      )}
      {message && <small>{message}</small>}
    </div>
  );
}
