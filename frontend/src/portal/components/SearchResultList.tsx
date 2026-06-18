import { Link } from "react-router-dom";
import { formatCmsDate, SearchResult } from "../../shared/api/client";
import { EmptyState } from "../../shared/components/AsyncStates";

export function SearchResultList({ query, results }: { query: string; results: SearchResult[] }) {
  if (results.length === 0) {
    return <EmptyState title="검색 결과가 없습니다." message="검색어를 줄이거나 폴더 탐색에서 문서를 찾아보세요." />;
  }

  return (
    <div className="cms4-result-list">
      {results.map((result) => (
        <Link className="cms4-result-row" to={`/documents/${result.documentId}`} key={result.documentId}>
          <span>
            <strong>{result.title}</strong>
            <p>{highlight(result.snippet, query)}</p>
            <small>
              {result.folderPath} · {result.author} · {formatCmsDate(result.updatedAt)} {result.hasAttachments ? "· 첨부 있음" : ""}
            </small>
          </span>
          <span className="cms4-score">{result.score.toFixed(1)}</span>
        </Link>
      ))}
    </div>
  );
}

function highlight(snippet: string, query: string) {
  if (!query || !snippet.toLowerCase().includes(query.toLowerCase())) {
    return snippet;
  }
  const index = snippet.toLowerCase().indexOf(query.toLowerCase());
  return (
    <>
      {snippet.slice(0, index)}
      <mark>{snippet.slice(index, index + query.length)}</mark>
      {snippet.slice(index + query.length)}
    </>
  );
}
