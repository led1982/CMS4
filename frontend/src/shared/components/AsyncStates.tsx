import { ReactNode } from "react";

export function LoadingState({ title = "Loading", rows = 3 }: { title?: string; rows?: number }) {
  return (
    <div className="cms4-state cms4-loading" role="status" aria-live="polite">
      <strong>{title}</strong>
      {Array.from({ length: rows }).map((_, index) => (
        <span className="cms4-skeleton" key={index} />
      ))}
    </div>
  );
}

export function ErrorState({ title = "Something went wrong", message, action }: { title?: string; message?: string; action?: ReactNode }) {
  return (
    <div className="cms4-state cms4-error" role="alert">
      <strong>{title}</strong>
      <p>{message ?? "Please retry or contact an operator with the trace ID from the API response."}</p>
      {action}
    </div>
  );
}

export function EmptyState({ title, message, action }: { title: string; message: string; action?: ReactNode }) {
  return (
    <div className="cms4-state cms4-empty">
      <strong>{title}</strong>
      <p>{message}</p>
      {action}
    </div>
  );
}

export function ForbiddenState() {
  return (
    <div className="cms4-state cms4-forbidden" role="alert">
      <strong>권한 없음</strong>
      <p>관리자 기능을 사용하려면 적절한 역할로 전환하거나 최고 관리자에게 권한을 요청하세요.</p>
    </div>
  );
}
