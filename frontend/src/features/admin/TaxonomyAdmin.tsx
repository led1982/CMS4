import { FormEvent, useState } from "react";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { useApi } from "../../services/apiClient";
import { getCategories } from "../portal/portalApi";
import { createCategory, createTag, listTags } from "./adminApi";

export function TaxonomyAdmin() {
  const [categoryName, setCategoryName] = useState("");
  const [tagName, setTagName] = useState("");
  const [message, setMessage] = useState<string | null>(null);
  const categories = useApi(getCategories, [message]);
  const tags = useApi(listTags, [message]);

  async function submitCategory(event: FormEvent) {
    event.preventDefault();
    await createCategory({ name: categoryName, ownerUserId: "admin", defaultAudienceId: "aud-all", sortOrder: 50 });
    setCategoryName("");
    setMessage("폴더가 생성되었습니다");
  }

  async function submitTag(event: FormEvent) {
    event.preventDefault();
    await createTag({ name: tagName });
    setTagName("");
    setMessage("태그가 생성되었습니다");
  }

  return (
    <div className="page-layout with-sidebar">
      <aside className="side-panel admin-nav">
        <a href="/admin/taxonomy">분류</a>
        <a href="/admin/access">권한</a>
        <a href="/admin/audit">감사</a>
      </aside>
      <section>
        <h1>분류 관리</h1>
        {message && <p className="inline-success">{message}</p>}
        {(categories.loading || tags.loading) && <LoadingPanel />}
        {(categories.error || tags.error) && <ErrorState error={(categories.error ?? tags.error)!} />}
        <div className="admin-grid">
          <form onSubmit={submitCategory}>
            <h2>새 폴더</h2>
            <label>
              이름
              <input value={categoryName} onChange={(event) => setCategoryName(event.target.value)} required />
            </label>
            <button type="submit">폴더 생성</button>
          </form>
          <form onSubmit={submitTag}>
            <h2>새 태그</h2>
            <label>
              이름
              <input value={tagName} onChange={(event) => setTagName(event.target.value)} required />
            </label>
            <button type="submit">태그 생성</button>
          </form>
        </div>
        <h2>폴더</h2>
        {!categories.data?.length ? (
          <EmptyState title="폴더가 없습니다" />
        ) : (
          <div className="table-list">
            {categories.data.map((category) => (
              <div className="table-row" key={category.id}>
                <span>{category.name}</span>
                <span>{category.slug}</span>
                <span>{category.active ? "활성" : "비활성"}</span>
              </div>
            ))}
          </div>
        )}
        <h2>태그</h2>
        <div className="tag-cloud">{tags.data?.map((tag) => <span key={tag.id}>{tag.name}</span>)}</div>
      </section>
    </div>
  );
}
