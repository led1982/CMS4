import { Link } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { StatusBadge } from "../../components/StatusBadge";
import { formatDate, useApi } from "../../services/apiClient";
import { searchContent } from "../portal/portalApi";

export function AuthorWorkspace() {
  const { data, error, loading } = useApi(() => searchContent({ status: "DRAFT", size: 100 }), []);

  if (loading) return <LoadingPanel label="작성 작업공간을 불러오는 중" />;
  if (error) return <ErrorState error={error} />;

  return (
    <section>
      <div className="section-heading">
        <h1>Author Workspace</h1>
        <Link className="button-link" to="/author/new">
          새 문서
        </Link>
      </div>
      {!data || data.items.length === 0 ? (
        <EmptyState title="수정 가능한 초안이 없습니다" action={<Link to="/author/new">문서 생성</Link>} />
      ) : (
        <div className="table-list">
          {data.items.map((item) => (
            <Link className="table-row" to={`/author/${item.id}`} key={item.id}>
              <span>{item.title}</span>
              <span>{item.category.name}</span>
              <StatusBadge status={item.status} />
              <span>{formatDate(item.updatedAt)}</span>
            </Link>
          ))}
        </div>
      )}
    </section>
  );
}
