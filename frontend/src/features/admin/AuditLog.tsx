import { FormEvent, useState } from "react";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { searchAuditEvents } from "./adminApi";

export function AuditLog() {
  const [action, setAction] = useState("");
  const [activeAction, setActiveAction] = useState("");
  const events = useApi(() => searchAuditEvents({ action: activeAction || undefined }), [activeAction]);

  function submit(event: FormEvent) {
    event.preventDefault();
    setActiveAction(action);
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <h1>감사 이력</h1>
        <form className="filter-form horizontal" onSubmit={submit}>
          <label>
            액션
            <input value={action} onChange={(event) => setAction(event.target.value)} />
          </label>
          <button type="submit">필터</button>
        </form>
        {events.loading && <LoadingPanel label="감사 이력을 불러오는 중" />}
        {events.error && <ErrorState error={events.error} />}
        {events.data?.items.length === 0 && <EmptyState title="감사 이력이 없습니다" />}
        <div className="table-list">
          {events.data?.items.map((event) => (
            <div className="table-row" key={event.id}>
              <span>{formatDate(event.occurredAt)}</span>
              <span>{event.actor.displayName}</span>
              <span>{event.action}</span>
              <span>{event.targetType}</span>
              <span>{event.summary}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
