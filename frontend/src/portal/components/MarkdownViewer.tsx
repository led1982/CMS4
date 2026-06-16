import { marked } from "marked";
import { TocItem } from "../../shared/api/client";

export function MarkdownViewer({ markdown, tableOfContents }: { markdown: string; tableOfContents?: TocItem[] }) {
  const html = marked.parse(markdown || "");
  const toc = tableOfContents ?? [];

  return (
    <div className="cms4-document-layout">
      <aside className="cms4-toc" aria-label="Table of contents">
        <strong>목차</strong>
        {toc.length === 0 ? (
          <p>섹션 없음</p>
        ) : (
          <ol>
            {toc.map((item) => (
              <li key={item.id} style={{ paddingLeft: `${Math.max(0, item.level - 1) * 10}px` }}>
                <a href={`#${item.id}`}>{item.title}</a>
              </li>
            ))}
          </ol>
        )}
      </aside>
      <article className="markdown-body cms4-markdown" dangerouslySetInnerHTML={{ __html: String(html) }} />
    </div>
  );
}
