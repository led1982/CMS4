import { ContentStatus, Priority } from "../services/apiClient";

const statusLabels: Record<ContentStatus, string> = {
  DRAFT: "임시저장",
  IN_REVIEW: "검수중",
  REJECTED: "반려",
  SCHEDULED: "예약",
  PUBLISHED: "발행",
  EXPIRED: "만료",
  ARCHIVED: "보관",
  DELETED: "삭제"
};

export function StatusBadge({ status }: { status: ContentStatus }) {
  return <span className={`badge status status-${status.toLowerCase().replace("_", "-")}`}>{statusLabels[status]}</span>;
}

export function PriorityBadge({ priority }: { priority: Priority }) {
  return <span className={`badge priority priority-${priority.toLowerCase()}`}>{priority === "NORMAL" ? "일반" : priority === "PINNED" ? "고정" : "긴급"}</span>;
}
