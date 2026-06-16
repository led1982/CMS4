import { FormEvent, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { PriorityBadge, StatusBadge } from "../../components/StatusBadge";
import { ContentType, formatContentType, formatDate, useApi } from "../../services/apiClient";
import { searchContent } from "./portalApi";

export function SearchResults() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [query, setQuery] = useState(searchParams.get("q") ?? "");
  const [type, setType] = useState<ContentType | "">((searchParams.get("contentType") as ContentType | null) ?? "");
  const categoryId = searchParams.get("categoryId") ?? undefined;

  const deps = useMemo(() => [searchParams.toString()], [searchParams]);
  const { data, error, loading } = useApi(
    () =>
      searchContent({
        q: searchParams.get("q") ?? undefined,
        contentType: (searchParams.get("contentType") as ContentType | null) ?? undefined,
        categoryId,
        acknowledgementRequired: searchParams.get("acknowledgementRequired") === "true" ? true : undefined,
        size: 50
      }),
    deps
  );

  function submit(event: FormEvent) {
    event.preventDefault();
    const next = new URLSearchParams(searchParams);
    query ? next.set("q", query) : next.delete("q");
    type ? next.set("contentType", type) : next.delete("contentType");
    setSearchParams(next);
  }

  return (
    <div className="page-layout with-sidebar">
      <aside className="side-panel">
        <h1>검색</h1>
        <form className="filter-form" onSubmit={submit}>
          <label>
            키워드
            <input value={query} onChange={(event) => setQuery(event.target.value)} />
          </label>
          <label>
            유형
            <select value={type} onChange={(event) => setType(event.target.value as ContentType | "")}>
              <option value="">전체</option>
              <option value="KNOWLEDGE_ARTICLE">지식 문서</option>
              <option value="DOCUMENT_RECORD">문서 기록</option>
              <option value="NOTICE">공지</option>
            </select>
          </label>
          <button type="submit">적용</button>
        </form>
      </aside>

      <section>
        <h2>{data ? `검색 결과 ${data.page.totalItems}건` : "검색 결과"}</h2>
        {loading && <LoadingPanel label="검색 결과를 불러오는 중" />}
        {error && <ErrorState error={error} />}
        {data && data.items.length === 0 && <EmptyState title="일치하는 콘텐츠가 없습니다" action={<Link to="/categories">폴더 탐색</Link>} />}
        {data && data.items.length > 0 && (
          <div className="list-stack">
            {data.items.map((item) => (
              <article className="content-row" key={item.id}>
                <div>
                  <Link to={`/content/${item.id}`}>{item.title}</Link>
                  <p>{item.summary}</p>
                  <small>
                    {item.category.name} · {formatContentType(item.contentType)} · {formatDate(item.updatedAt)}
                  </small>
                </div>
                <div className="row-meta">
                  <StatusBadge status={item.status} />
                  <PriorityBadge priority={item.priority} />
                </div>
              </article>
            ))}
          </div>
        )}
      </section>
    </div>
  );
}
