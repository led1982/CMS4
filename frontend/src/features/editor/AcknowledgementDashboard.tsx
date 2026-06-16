import { useEffect, useState } from "react";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { getAcknowledgementReport, searchContent } from "../portal/portalApi";

export function AcknowledgementDashboard() {
  const notices = useApi(() => searchContent({ contentType: "NOTICE", acknowledgementRequired: true, size: 20 }), []);
  const [contentId, setContentId] = useState("");

  useEffect(() => {
    if (!contentId && notices.data?.items[0]) {
      setContentId(notices.data.items[0].id);
    }
  }, [notices.data, contentId]);

  const report = useApi(() => (contentId ? getAcknowledgementReport(contentId) : Promise.resolve(null)), [contentId]);

  if (notices.loading) return <LoadingPanel label="확인 현황을 불러오는 중" />;
  if (notices.error) return <ErrorState error={notices.error} />;
  if (!notices.data || notices.data.items.length === 0) return <EmptyState title="확인이 필요한 공지가 없습니다" />;

  return (
    <section>
      <h1>Acknowledgement Dashboard</h1>
      <label>
        공지
        <select value={contentId} onChange={(event) => setContentId(event.target.value)}>
          {notices.data.items.map((item) => (
            <option key={item.id} value={item.id}>
              {item.title}
            </option>
          ))}
        </select>
      </label>
      {report.loading && <LoadingPanel label="보고서를 불러오는 중" />}
      {report.error && <ErrorState error={report.error} />}
      {report.data && (
        <>
          <div className="metric-grid">
            <div>
              <strong>{report.data.targetedCount}</strong>
              <span>대상</span>
            </div>
            <div>
              <strong>{report.data.acknowledgedCount}</strong>
              <span>완료</span>
            </div>
            <div>
              <strong>{report.data.pendingCount}</strong>
              <span>대기</span>
            </div>
            <div>
              <strong>{Math.round(report.data.completionRate * 100)}%</strong>
              <span>완료율</span>
            </div>
          </div>
          <div className="table-list">
            {report.data.items.map((item) => (
              <div className="table-row" key={item.user.id}>
                <span>{item.user.displayName}</span>
                <span>{item.department}</span>
                <span>{item.status}</span>
                <span>{formatDate(item.acknowledgedAt)}</span>
              </div>
            ))}
          </div>
        </>
      )}
    </section>
  );
}
