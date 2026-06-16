import { marked } from "marked";
import { useMemo } from "react";

export function MarkdownEditor({ value, onChange }: { value: string; onChange: (value: string) => void }) {
  const html = useMemo(() => String(marked.parse(value || "")), [value]);
  const toc = useMemo(
    () =>
      (value || "")
        .split(/\r?\n/)
        .filter((line) => /^#{1,3}\s+/.test(line))
        .map((line) => line.replace(/^#{1,3}\s+/, "")),
    [value]
  );

  return (
    <div className="cms4-editor-split">
      <label className="cms4-editor-pane">
        <span>Markdown</span>
        <textarea value={value} onChange={(event) => onChange(event.target.value)} rows={18} />
      </label>
      <div className="cms4-editor-pane">
        <span>Preview</span>
        <div className="cms4-preview-grid">
          <aside>
            <strong>목차</strong>
            {toc.length === 0 ? <p>제목을 입력하세요.</p> : toc.map((item) => <p key={item}>{item}</p>)}
          </aside>
          <article className="markdown-body" dangerouslySetInnerHTML={{ __html: html }} />
        </div>
      </div>
    </div>
  );
}
