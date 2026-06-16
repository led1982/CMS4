import { ContentDetail } from "../../services/apiClient";
import { StatusBadge } from "../../components/StatusBadge";

export function ContentWorkflowStates({ content }: { content: ContentDetail }) {
  return (
    <aside className="workflow-panel">
      <h2>Workflow</h2>
      <dl>
        <dt>상태</dt>
        <dd>
          <StatusBadge status={content.status} />
        </dd>
        <dt>담당자</dt>
        <dd>{content.owner.displayName}</dd>
        <dt>대상</dt>
        <dd>{content.audience.name}</dd>
        <dt>리비전</dt>
        <dd>{content.revisionNumber}</dd>
        <dt>최근 결정</dt>
        <dd>{content.workflow?.latestDecision ?? "없음"}</dd>
        <dt>코멘트</dt>
        <dd>{content.workflow?.latestComments ?? "-"}</dd>
      </dl>
    </aside>
  );
}
