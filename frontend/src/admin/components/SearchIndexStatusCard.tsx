import { SystemHealthResponse } from "../../shared/api/client";

export function SearchIndexStatusCard({ health }: { health?: SystemHealthResponse | null }) {
  const status = health?.searchIndex ?? "UNKNOWN";
  return (
    <div className="cms4-metric-card">
      <span>Search index</span>
      <strong>{status}</strong>
      <small>관리자는 발행/게시중단 후 색인 상태를 확인합니다.</small>
    </div>
  );
}
