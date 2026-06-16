import { useState } from "react";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { StatusBadge } from "../../components/StatusBadge";
import { ContentDetail, ContentSummary, useApi } from "../../services/apiClient";
import { getContent } from "../portal/portalApi";
import { getReviewQueue, publishContent, reviewContent } from "../authoring/contentWorkflowApi";

export function ReviewQueue() {
  const [selected, setSelected] = useState<ContentSummary | null>(null);
  const [decisionMessage, setDecisionMessage] = useState<string | null>(null);
  const queue = useApi(getReviewQueue, [decisionMessage]);
  const detail = useApi<ContentDetail | null>(() => (selected ? getContent(selected.id) : Promise.resolve(null)), [selected?.id, decisionMessage]);

  async function decide(decision: "APPROVE" | "REJECT" | "REQUEST_CHANGES") {
    if (!detail.data) return;
    const updated = await reviewContent(detail.data.id, detail.data.versionToken, decision, decision === "APPROVE" ? "승인" : "수정 필요");
    setDecisionMessage(`${updated.title}: ${updated.workflow?.latestDecision}`);
  }

  async function publish() {
    if (!detail.data) return;
    const updated = await publishContent(detail.data.id, detail.data.versionToken);
    setDecisionMessage(`${updated.title}: 발행됨`);
  }

  return (
    <div className="page-layout with-sidebar">
      <aside className="side-panel">
        <h1>Review Queue</h1>
        {queue.loading && <LoadingPanel label="검토 Queue를 불러오는 중" />}
        {queue.error && <ErrorState error={queue.error} />}
        {queue.data?.length === 0 && <EmptyState title="검토할 문서가 없습니다" />}
        {queue.data?.map((item) => (
          <button className="queue-item" key={item.id} onClick={() => setSelected(item)}>
            <span>{item.title}</span>
            <StatusBadge status={item.status} />
          </button>
        ))}
      </aside>
      <section>
        {decisionMessage && <p className="inline-success">{decisionMessage}</p>}
        {detail.loading && selected && <LoadingPanel label="검토 상세를 불러오는 중" />}
        {detail.error && <ErrorState error={detail.error} />}
        {!selected && <EmptyState title="검토할 문서를 선택하세요" />}
        {detail.data && (
          <article className="review-detail">
            <h2>{detail.data.title}</h2>
            <p>{detail.data.summary}</p>
            <dl className="metadata-grid">
              <dt>폴더</dt>
              <dd>{detail.data.category.name}</dd>
              <dt>대상</dt>
              <dd>{detail.data.audience.name}</dd>
              <dt>작성자</dt>
              <dd>{detail.data.author?.displayName}</dd>
              <dt>첨부파일</dt>
              <dd>{detail.data.attachments.length}</dd>
            </dl>
            <div className="button-group">
              <button onClick={() => decide("APPROVE")}>승인</button>
              <button onClick={() => decide("REQUEST_CHANGES")}>수정 요청</button>
              <button onClick={() => decide("REJECT")}>반려</button>
              {detail.data.workflow?.latestDecision === "APPROVED" && <button onClick={publish}>발행</button>}
            </div>
          </article>
        )}
      </section>
    </div>
  );
}
