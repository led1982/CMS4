import { FormEvent, useMemo, useState } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { useCms4Resource } from "../../shared/api/client";
import { ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { SearchResultList } from "../components/SearchResultList";
import { searchPortal } from "../api/searchQueries";

export function PortalSearchResultPage() {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const query = params.get("q") ?? "";
  const sort = params.get("sort") ?? "relevance";
  const [draftQuery, setDraftQuery] = useState(query);
  const search = useCms4Resource(() => searchPortal(query, sort), [query, sort]);
  const summary = useMemo(() => `${search.data?.total ?? 0} results · ${sort}`, [search.data?.total, sort]);

  function submit(event: FormEvent) {
    event.preventDefault();
    navigate(`/search?q=${encodeURIComponent(draftQuery)}&sort=${encodeURIComponent(sort)}`);
  }

  return (
    <section className="cms4-panel">
      <form className="cms4-search-page-form" role="search" onSubmit={submit}>
        <label className="sr-only" htmlFor="search-results-q">
          검색어
        </label>
        <input id="search-results-q" value={draftQuery} onChange={(event) => setDraftQuery(event.target.value)} placeholder="제목 또는 본문 검색" />
        <button type="submit">검색</button>
        <select aria-label="Sort" value={sort} onChange={(event) => navigate(`/search?q=${encodeURIComponent(query)}&sort=${event.target.value}`)}>
          <option value="relevance">관련도순</option>
          <option value="latest">최신순</option>
        </select>
      </form>
      <div className="section-heading">
        <h1>검색 결과</h1>
        <span>{summary}</span>
      </div>
      {search.loading && <LoadingState title="검색 중" rows={5} />}
      {search.error && <ErrorState title="검색 오류" message={search.error.message} />}
      {search.data && <SearchResultList query={query} results={search.data.results} />}
    </section>
  );
}
