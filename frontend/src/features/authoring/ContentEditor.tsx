import { FormEvent, useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { Category, ContentCreateRequest, ContentDetail, ContentType, Priority, useApi } from "../../services/apiClient";
import { getCategories, getContent } from "../portal/portalApi";
import { attachFile, createContent, submitForReview, updateContent } from "./contentWorkflowApi";
import { ContentWorkflowStates } from "./ContentWorkflowStates";
import { renderSafeMarkdown } from "../../utils/safeMarkdown";

const defaultDraft: ContentCreateRequest = {
  contentType: "NOTICE",
  title: "",
  summary: "",
  body: "",
  categoryId: "cat-hr",
  audienceId: "aud-all",
  ownerUserId: "author",
  tags: ["Policy"],
  priority: "NORMAL",
  requiresAcknowledgement: false
};

export function ContentEditor() {
  const { contentId } = useParams();
  const navigate = useNavigate();
  const [draft, setDraft] = useState<ContentCreateRequest>(defaultDraft);
  const [content, setContent] = useState<ContentDetail | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<Error | null>(null);
  const [saving, setSaving] = useState(false);
  const contentState = useApi(() => (contentId ? getContent(contentId) : Promise.resolve(null)), [contentId]);
  const categoryState = useApi(getCategories, []);

  useEffect(() => {
    if (contentState.data) {
      const loaded = contentState.data;
      setContent(loaded);
      setDraft({
        contentType: loaded.contentType,
        title: loaded.title,
        summary: loaded.summary,
        body: loaded.body,
        categoryId: loaded.category.id,
        audienceId: loaded.audience.id,
        ownerUserId: loaded.owner.id,
        tags: loaded.tags,
        priority: loaded.priority,
        requiresAcknowledgement: loaded.requiresAcknowledgement,
        effectiveFrom: loaded.effectiveFrom,
        expiresAt: loaded.expiresAt
      });
    }
  }, [contentState.data]);

  const toc = useMemo(() => {
    return (draft.body ?? "")
      .split("\n")
      .filter((line) => line.startsWith("#"))
      .map((line) => line.replace(/^#+\s*/, ""));
  }, [draft.body]);

  if (contentState.loading || categoryState.loading) return <LoadingPanel label="에디터를 불러오는 중" />;
  if (contentState.error) return <ErrorState error={contentState.error} />;
  if (categoryState.error) return <ErrorState error={categoryState.error} />;

  async function save(event?: FormEvent) {
    event?.preventDefault();
    setSaving(true);
    setError(null);
    try {
      const saved = content
        ? await updateContent(content.id, { ...draft, versionToken: content.versionToken, changeSummary: "초안 저장" })
        : await createContent(draft);
      setContent(saved);
      setMessage("초안이 저장되었습니다");
      if (!content) {
        navigate(`/author/${saved.id}`, { replace: true });
      }
    } catch (reason) {
      setError(reason as Error);
    } finally {
      setSaving(false);
    }
  }

  async function submit() {
    if (!content) {
      await save();
      return;
    }
    setSaving(true);
    setError(null);
    try {
      const submitted = await submitForReview(content.id, content.versionToken, "Submitted from editor");
      setContent(submitted);
      setMessage("검토 요청을 등록했습니다");
    } catch (reason) {
      setError(reason as Error);
    } finally {
      setSaving(false);
    }
  }

  async function addAttachment() {
    if (!content) {
      setMessage("첨부파일을 추가하기 전에 초안을 저장하세요");
      return;
    }
    const updated = await attachFile(content.id, { fileName: "policy-reference.pdf", mimeType: "application/pdf", sizeBytes: 256000 });
    setContent({ ...content, attachments: [...content.attachments, updated] });
  }

  const categories = categoryState.data ?? [];

  return (
    <div className="editor-layout">
      <form className="editor-main" onSubmit={save}>
        <div className="section-heading">
          <h1>{content ? "문서 수정" : "새 문서"}</h1>
          <div className="button-group">
            <button type="submit" disabled={saving}>
              초안 저장
            </button>
            <button type="button" disabled={saving || content?.status === "IN_REVIEW"} onClick={submit}>
              검토 요청
            </button>
          </div>
        </div>
        {message && <p className="inline-success">{message}</p>}
        {error && <ErrorState error={error} />}
        <label>
          제목
          <input value={draft.title} onChange={(event) => setDraft({ ...draft, title: event.target.value })} required />
        </label>
        <label>
          요약
          <textarea value={draft.summary} onChange={(event) => setDraft({ ...draft, summary: event.target.value })} rows={2} />
        </label>
        <div className="editor-split">
          <label>
            Markdown
            <textarea value={draft.body} onChange={(event) => setDraft({ ...draft, body: event.target.value })} rows={18} />
          </label>
          <section className="preview-pane">
            <h2>Preview</h2>
            <div className="markdown-body" dangerouslySetInnerHTML={{ __html: renderSafeMarkdown(draft.body) }} />
          </section>
        </div>
      </form>

      <aside className="metadata-panel">
        {content ? <ContentWorkflowStates content={content} /> : <EmptyState title="초안 메타데이터" />}
        <label>
          콘텐츠 유형
          <select value={draft.contentType} onChange={(event) => setDraft({ ...draft, contentType: event.target.value as ContentType })}>
            <option value="NOTICE">공지</option>
            <option value="KNOWLEDGE_ARTICLE">지식 문서</option>
            <option value="DOCUMENT_RECORD">문서 기록</option>
          </select>
        </label>
        <label>
          폴더
          <select value={draft.categoryId} onChange={(event) => setDraft({ ...draft, categoryId: event.target.value })}>
            {flattenCategories(categories).map((category) => (
              <option key={category.id} value={category.id}>
                {category.name}
              </option>
            ))}
          </select>
        </label>
        <label>
          우선순위
          <select value={draft.priority} onChange={(event) => setDraft({ ...draft, priority: event.target.value as Priority })}>
            <option value="NORMAL">일반</option>
            <option value="PINNED">고정</option>
            <option value="URGENT">긴급</option>
          </select>
        </label>
        <label className="checkbox-row">
          <input
            type="checkbox"
            checked={Boolean(draft.requiresAcknowledgement)}
            onChange={(event) => setDraft({ ...draft, requiresAcknowledgement: event.target.checked })}
          />
          확인 필요
        </label>
        <section>
          <h2>목차</h2>
          {toc.length === 0 ? <EmptyState title="제목이 없습니다" /> : <ol>{toc.map((heading) => <li key={heading}>{heading}</li>)}</ol>}
        </section>
        <section>
          <h2>첨부파일</h2>
          <button type="button" onClick={addAttachment}>
            PDF 추가
          </button>
          {content?.attachments.map((attachment) => (
            <p key={attachment.id}>
              {attachment.fileName} · {attachment.validationStatus}
            </p>
          ))}
        </section>
      </aside>
    </div>
  );
}

function flattenCategories(categories: Category[]): Category[] {
  return categories.flatMap((category) => [category, ...flattenCategories(category.children ?? [])]);
}
