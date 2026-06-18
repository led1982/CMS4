import { FormEvent, useState } from "react";
import { createAdminFolder, getAdminFolders } from "../api/adminContentQueries";
import { FolderNode, useCms4Resource } from "../../shared/api/client";
import { EmptyState, ErrorState, LoadingState } from "../../shared/components/AsyncStates";
import { PermissionGuard } from "../../shared/auth/PermissionGuard";

export function AdminFolderManagementPage() {
  const folders = useCms4Resource(getAdminFolders, []);
  const [name, setName] = useState("");
  const [message, setMessage] = useState("");
  const roots = folders.data ?? [];

  async function submit(event: FormEvent) {
    event.preventDefault();
    setMessage("");
    try {
      await createAdminFolder({ name, published: true });
      setName("");
      setMessage("폴더가 생성되었습니다. 새로고침하면 트리에 반영됩니다.");
    } catch (error) {
      setMessage(error instanceof Error ? error.message : "폴더 생성 실패");
    }
  }

  return (
    <PermissionGuard roles={["CONTENT_MANAGER", "SUPER_ADMIN"]}>
      <div className="cms4-admin-grid-page">
        <section className="cms4-panel">
          <h1>폴더 관리</h1>
          {folders.loading && <LoadingState title="폴더 로딩" rows={6} />}
          {folders.error && <ErrorState title="폴더 오류" message={folders.error.message} />}
          {!folders.loading && roots.length === 0 && <EmptyState title="폴더가 없습니다." message="첫 루트 폴더를 생성하세요." />}
          <div className="cms4-folder-tree admin">
            {roots.map((node) => (
              <FolderAdminBranch node={node} key={node.folder.id} />
            ))}
          </div>
        </section>
        <section className="cms4-panel">
          <h2>생성 / 수정 패널</h2>
          <form className="cms4-form-stack" onSubmit={submit}>
            <label>
              폴더명
              <input value={name} onChange={(event) => setName(event.target.value)} required maxLength={120} />
            </label>
            <label className="checkbox-row">
              <input type="checkbox" defaultChecked />
              게시 폴더로 생성
            </label>
            <button type="submit">저장</button>
          </form>
          {message && <p className="inline-success">{message}</p>}
          <p className="cms4-muted">드래그 정렬과 이동은 API에서 순환 계층을 차단하며, 이 화면은 MVP에서 검증 가능한 패널과 상태를 제공합니다.</p>
        </section>
      </div>
    </PermissionGuard>
  );
}

function FolderAdminBranch({ node }: { node: FolderNode }) {
  return (
    <div className="cms4-admin-folder-node">
      <strong>{node.folder.name}</strong>
      <small>
        {node.folder.path} · {node.folder.published ? "Published" : "Hidden"}
      </small>
      <div className="cms4-tree-children">
        {node.children.map((child) => (
          <FolderAdminBranch node={child} key={child.folder.path} />
        ))}
      </div>
    </div>
  );
}
