import { Link } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { PriorityBadge, StatusBadge } from "../../components/StatusBadge";
import { formatAcknowledgementStatus, formatContentType, formatDate, useApi } from "../../services/apiClient";
import { getPortalHome } from "./portalApi";

export function PortalHome() {
  const { data, error, loading } = useApi(getPortalHome, []);

  if (loading) return <LoadingPanel label="포털 홈을 불러오는 중" />;
  if (error) return <ErrorState error={error} />;
  if (!data) return <EmptyState title="포털 콘텐츠를 사용할 수 없습니다" />;

  return (
    <div className="page-grid portal-home">
      <section className="section-full">
        <div className="section-heading">
          <h1>포털 홈</h1>
          <Link className="button-link" to="/search">
            검색
          </Link>
        </div>
        <div className="notice-strip">
          {data.requiredNotices.length === 0 ? (
            <EmptyState title="확인이 필요한 공지가 없습니다" />
          ) : (
            data.requiredNotices.map((item) => (
              <article className="content-row content-row-urgent" key={item.id}>
                <div>
                  <Link to={`/content/${item.id}`}>{item.title}</Link>
                  <p>{item.summary}</p>
                </div>
                <div className="row-meta">
                  <PriorityBadge priority={item.priority} />
                  <span>{formatAcknowledgementStatus(item.acknowledgementStatus)}</span>
                </div>
              </article>
            ))
          )}
        </div>
      </section>

      <section>
        <h2>고정 콘텐츠</h2>
        <div className="list-stack">
          {data.pinnedContent.map((item) => (
            <article className="content-row" key={item.id}>
              <div>
                <Link to={`/content/${item.id}`}>{item.title}</Link>
                <p>{item.category.name} · {formatDate(item.updatedAt)}</p>
              </div>
              <PriorityBadge priority={item.priority} />
            </article>
          ))}
        </div>
      </section>

      <section>
        <h2>폴더</h2>
        <div className="category-list">
          {data.categories.map((category) => (
            <Link key={category.id} to={`/search?categoryId=${category.id}`}>
              {category.name}
            </Link>
          ))}
        </div>
      </section>

      <section className="section-full">
        <h2>최근 수정</h2>
        <div className="table-list">
          {data.recentContent.map((item) => (
            <Link className="table-row" to={`/content/${item.id}`} key={item.id}>
              <span>{item.title}</span>
              <span>{formatContentType(item.contentType)}</span>
              <span>{item.category.name}</span>
              <StatusBadge status={item.status} />
              <span>{formatDate(item.updatedAt)}</span>
            </Link>
          ))}
        </div>
      </section>
    </div>
  );
}
