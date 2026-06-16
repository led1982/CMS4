import { FormEvent, useState } from "react";
import { Link, NavLink, Route, Routes, useNavigate } from "react-router-dom";
import { getCms4Persona, personaRoles } from "../api/client";
import { PortalDocumentDetailPage } from "../../portal/pages/PortalDocumentDetailPage";
import { PortalFolderTreePage } from "../../portal/pages/PortalFolderTreePage";
import { PortalHomePage } from "../../portal/pages/PortalHomePage";
import { PortalSearchResultPage } from "../../portal/pages/PortalSearchResultPage";
import { AdminAttachmentManagementPage } from "../../admin/pages/AdminAttachmentManagementPage";
import { AdminAuditLogPage } from "../../admin/pages/AdminAuditLogPage";
import { AdminBackupRestoreGuidePage } from "../../admin/pages/AdminBackupRestoreGuidePage";
import { AdminDashboardPage } from "../../admin/pages/AdminDashboardPage";
import { AdminDocumentEditorPage } from "../../admin/pages/AdminDocumentEditorPage";
import { AdminDocumentListPage } from "../../admin/pages/AdminDocumentListPage";
import { AdminFolderManagementPage } from "../../admin/pages/AdminFolderManagementPage";
import { AdminPdfImportPage } from "../../admin/pages/AdminPdfImportPage";
import { AdminSystemHealthPage } from "../../admin/pages/AdminSystemHealthPage";

export function AppRoutes() {
  const navigate = useNavigate();
  const [query, setQuery] = useState("");
  const [persona, setPersonaState] = useState(getCms4Persona());

  function submit(event: FormEvent) {
    event.preventDefault();
    navigate(`/search?q=${encodeURIComponent(query)}`);
  }

  function setPersona(value: string) {
    localStorage.setItem("cms4.persona", value);
    localStorage.setItem("cms.persona", value);
    setPersonaState(value);
  }

  const roles = personaRoles(persona).join(", ");

  return (
    <div className="cms4-shell">
      <header className="cms4-topbar">
        <Link className="cms4-brand" to="/">
          Company CMS
        </Link>
        <form className="cms4-header-search" role="search" onSubmit={submit}>
          <label className="sr-only" htmlFor="cms4-global-search">
            Search portal documents
          </label>
          <input id="cms4-global-search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Search published documents" />
          <button type="submit">검색</button>
        </form>
        <div className="cms4-persona">
          <span title={roles}>{persona}</span>
          <select aria-label="Development persona" value={persona} onChange={(event) => setPersona(event.target.value)}>
            <option value="employee">Employee</option>
            <option value="content-manager">Content manager</option>
            <option value="operator">Operator</option>
            <option value="admin">Super admin</option>
          </select>
        </div>
      </header>
      <nav className="cms4-primary-nav" aria-label="Primary">
        <NavLink to="/">포털 홈</NavLink>
        <NavLink to="/folders">폴더 탐색</NavLink>
        <NavLink to="/search">검색</NavLink>
        <NavLink to="/admin">관리자</NavLink>
        <NavLink to="/admin/documents">문서</NavLink>
        <NavLink to="/admin/system-health">시스템</NavLink>
      </nav>
      <main className="cms4-main">
        <Routes>
          <Route path="/" element={<PortalHomePage />} />
          <Route path="/folders" element={<PortalFolderTreePage />} />
          <Route path="/folders/:folderId" element={<PortalFolderTreePage />} />
          <Route path="/documents/:documentId" element={<PortalDocumentDetailPage />} />
          <Route path="/search" element={<PortalSearchResultPage />} />
          <Route path="/admin" element={<AdminDashboardPage />} />
          <Route path="/admin/folders" element={<AdminFolderManagementPage />} />
          <Route path="/admin/documents" element={<AdminDocumentListPage />} />
          <Route path="/admin/documents/new" element={<AdminDocumentEditorPage />} />
          <Route path="/admin/documents/:documentId/edit" element={<AdminDocumentEditorPage />} />
          <Route path="/admin/pdf-import" element={<AdminPdfImportPage />} />
          <Route path="/admin/attachments" element={<AdminAttachmentManagementPage />} />
          <Route path="/admin/audit-logs" element={<AdminAuditLogPage />} />
          <Route path="/admin/system-health" element={<AdminSystemHealthPage />} />
          <Route path="/admin/backup-restore" element={<AdminBackupRestoreGuidePage />} />
          <Route path="/categories" element={<PortalFolderTreePage />} />
          <Route path="/content/:documentId" element={<PortalDocumentDetailPage />} />
          <Route path="/admin/audit" element={<AdminAuditLogPage />} />
          <Route path="*" element={<PortalHomePage />} />
        </Routes>
      </main>
    </div>
  );
}
