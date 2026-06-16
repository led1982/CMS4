import { ContentStatus, Priority } from "../services/apiClient";

const statusLabels: Record<ContentStatus, string> = {
  DRAFT: "초안",
  IN_REVIEW: "검토중",
  REJECTED: "반려",
  SCHEDULED: "예약됨",
  PUBLISHED: "발행됨",
  UNPUBLISHED: "게시중단",
  EXPIRED: "만료",
  ARCHIVED: "보관됨",
  DELETED: "삭제됨"
};

export function StatusBadge({ status }: { status: ContentStatus }) {
  return <span className={`badge status status-${status.toLowerCase().replace("_", "-")}`}>{statusLabels[status]}</span>;
}

export function PriorityBadge({ priority }: { priority: Priority }) {
  return <span className={`badge priority priority-${priority.toLowerCase()}`}>{priority === "NORMAL" ? "일반" : priority === "PINNED" ? "고정" : "긴급"}</span>;
}
