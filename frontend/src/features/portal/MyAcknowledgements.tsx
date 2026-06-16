import { Link } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { listMyAcknowledgements } from "./acknowledgementApi";

export function MyAcknowledgements() {
  const { data, error, loading } = useApi(() => listMyAcknowledgements(), []);

  if (loading) return <LoadingPanel label="확인 문서를 불러오는 중" />;
  if (error) return <ErrorState error={error} />;
  if (!data || data.length === 0) return <EmptyState title="확인이 필요한 문서가 없습니다" />;

  return (
    <section>
      <h1>내 확인 문서</h1>
      <div className="table-list">
        {data.map((item) => (
          <Link className="table-row" to={`/content/${item.content.id}`} key={item.content.id}>
            <span>{item.content.title}</span>
            <span>{item.status}</span>
            <span>기한 {formatDate(item.dueAt)}</span>
            <span>{item.acknowledgedAt ? `완료 ${formatDate(item.acknowledgedAt)}` : "대기"}</span>
          </Link>
        ))}
      </div>
    </section>
  );
}
