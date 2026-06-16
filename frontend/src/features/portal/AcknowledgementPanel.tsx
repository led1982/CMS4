import { useState } from "react";
import { ApiError, ContentDetail, formatAcknowledgementStatus } from "../../services/apiClient";
import { acknowledgeNotice } from "./acknowledgementApi";

export function AcknowledgementPanel({ content, onAcknowledged }: { content: ContentDetail; onAcknowledged: () => void }) {
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  if (!content.requiresAcknowledgement) {
    return null;
  }

  async function acknowledge() {
    setSaving(true);
    setError(null);
    try {
      await acknowledgeNotice(content.id);
      onAcknowledged();
    } catch (reason) {
      setError(reason instanceof ApiError ? reason.payload.message : "확인 처리를 완료할 수 없습니다");
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="action-panel">
      <div>
        <h2>확인 처리</h2>
        <p>상태: {formatAcknowledgementStatus(content.acknowledgementStatus)}</p>
      </div>
      {content.acknowledgementStatus !== "COMPLETED" && (
        <button onClick={acknowledge} disabled={saving}>
          {saving ? "저장 중" : "확인"}
        </button>
      )}
      {error && <p className="inline-error">{error}</p>}
    </section>
  );
}
