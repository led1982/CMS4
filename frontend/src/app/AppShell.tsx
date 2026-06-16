import { FormEvent, useEffect, useMemo, useState } from "react";
import type { ReactNode } from "react";
import { Link, NavLink, Route, Routes, useLocation, useNavigate } from "react-router-dom";
import { apiRequest, getPersona, setPersona, UserProfile } from "../services/apiClient";
import { PortalHome } from "../features/portal/PortalHome";
import { SearchResults } from "../features/portal/SearchResults";
import { CategoryBrowse } from "../features/portal/CategoryBrowse";
import { ContentDetail } from "../features/portal/ContentDetail";
import { MyAcknowledgements } from "../features/portal/MyAcknowledgements";
import { AuthorWorkspace } from "../features/authoring/AuthorWorkspace";
import { ContentEditor } from "../features/authoring/ContentEditor";
import { ReviewQueue } from "../features/review/ReviewQueue";
import { TaxonomyAdmin } from "../features/admin/TaxonomyAdmin";
import { AccessAdmin } from "../features/admin/AccessAdmin";
import { AuditLog } from "../features/admin/AuditLog";
import { AcknowledgementDashboard } from "../features/editor/AcknowledgementDashboard";
import { BackupJobsPage, DeploymentRecordsPage, HealthStatusPage, MigrationJobsPage, SoftwareAssetsPage } from "../features/operations/OperationsPages";
import {
  ChangeRequestsPage,
  DeliverablesPage,
  MembersPage,
  RiskIssuePage,
  SchedulePage,
  ScopePage
} from "../features/project-management/ProjectManagementPages";

export function AppShell() {
  const [persona, setPersonaState] = useState(getPersona());
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [query, setQuery] = useState("");
  const navigate = useNavigate();
  const location = useLocation();

  useEffect(() => {
    apiRequest<UserProfile>("/api/v1/me").then(setProfile).catch(() => setProfile(null));
    const listener = () => {
      setPersonaState(getPersona());
      apiRequest<UserProfile>("/api/v1/me").then(setProfile).catch(() => setProfile(null));
    };
    window.addEventListener("cms-persona-changed", listener);
    return () => window.removeEventListener("cms-persona-changed", listener);
  }, [persona]);

  const roles = profile?.roles ?? ["EMPLOYEE"];
  const canAuthor = useMemo(() => roles.some((role) => ["AUTHOR", "EDITOR", "ADMINISTRATOR"].includes(role)), [roles]);
  const canReview = useMemo(() => roles.some((role) => ["REVIEWER", "EDITOR", "ADMINISTRATOR"].includes(role)), [roles]);
  const canEdit = useMemo(() => roles.some((role) => ["EDITOR", "ADMINISTRATOR"].includes(role)), [roles]);
  const canAdmin = useMemo(() => roles.includes("ADMINISTRATOR"), [roles]);
  const canOperate = useMemo(() => roles.some((role) => ["OPERATOR", "ADMINISTRATOR"].includes(role)), [roles]);
  const canProject = useMemo(() => roles.some((role) => ["PM", "ADMINISTRATOR"].includes(role)), [roles]);
  const isWorkbench = /^\/(admin|author|review|editor)/.test(location.pathname);

  function onSearch(event: FormEvent) {
    event.preventDefault();
    navigate(`/search?q=${encodeURIComponent(query)}`);
  }

  return (
    <div className="app-shell">
      <header className="global-header">
        <Link className="brand" to="/">
          CMS
        </Link>
        <form className="header-search" onSubmit={onSearch} role="search">
          <label className="sr-only" htmlFor="global-search">
            콘텐츠 검색
          </label>
          <input id="global-search" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="문서 제목 또는 본문 검색" />
          <button type="submit" title="Search">
            검색
          </button>
        </form>
        <div className="persona-control">
          <span>{profile?.displayName ?? "사용자 확인 중"}</span>
          <select
            aria-label="개발 persona"
            value={persona}
            onChange={(event) => {
              setPersona(event.target.value);
              setPersonaState(event.target.value);
            }}
          >
            <option value="employee">Employee</option>
            <option value="author">Author</option>
            <option value="reviewer">Reviewer</option>
            <option value="editor">Editor</option>
            <option value="admin">Admin</option>
            <option value="operator">Operator</option>
            <option value="pm">PM</option>
          </select>
        </div>
      </header>

      {isWorkbench ? (
        <div className="workbench-shell">
          <aside className="app-sidebar">
            <nav aria-label="관리자 메뉴">
              <NavGroup title="콘텐츠관리">
                {canAuthor && <NavLink to="/author">문서 작성</NavLink>}
                {canReview && <NavLink to="/review">검토 Queue</NavLink>}
                {canEdit && <NavLink to="/editor/acknowledgements">확인 현황</NavLink>}
                {canAdmin && <NavLink to="/admin/taxonomy">분류 관리</NavLink>}
              </NavGroup>
              {canOperate && (
                <NavGroup title="운영관리">
                  <NavLink to="/admin/operations/health">Health</NavLink>
                  <NavLink to="/admin/audit">감사 로그</NavLink>
                  <NavLink to="/admin/operations/software-assets">Software Assets</NavLink>
                  <NavLink to="/admin/operations/deployments">Deployments</NavLink>
                </NavGroup>
              )}
              {canOperate && (
                <NavGroup title="데이터관리">
                  <NavLink to="/admin/data/backups">Backups</NavLink>
                  <NavLink to="/admin/data/migrations">Migrations</NavLink>
                </NavGroup>
              )}
              {canProject && (
                <NavGroup title="프로젝트관리">
                  <NavLink to="/admin/project/schedules">Schedules</NavLink>
                  <NavLink to="/admin/project/scope">Scope</NavLink>
                  <NavLink to="/admin/project/members">Members</NavLink>
                  <NavLink to="/admin/project/risks">Risks & Issues</NavLink>
                  <NavLink to="/admin/project/deliverables">Deliverables</NavLink>
                  <NavLink to="/admin/project/change-requests">Change Requests</NavLink>
                </NavGroup>
              )}
              {canAdmin && (
                <NavGroup title="관리자">
                  <NavLink to="/admin/access">권한 관리</NavLink>
                </NavGroup>
              )}
            </nav>
          </aside>
          <main className="main-surface workbench-content">
            <AppRoutes />
          </main>
        </div>
      ) : (
        <>
          <nav className="primary-nav" aria-label="포털 메뉴">
            <NavLink to="/">홈</NavLink>
            <NavLink to="/categories">Folder Browse</NavLink>
            <NavLink to="/search">Search</NavLink>
            <NavLink to="/acknowledgements">내 확인 문서</NavLink>
            {(canAuthor || canReview || canEdit || canAdmin || canOperate || canProject) && <NavLink to={defaultWorkbenchRoute({ canAuthor, canReview, canEdit, canAdmin, canOperate, canProject })}>관리 업무</NavLink>}
          </nav>
          <main className="main-surface">
            <AppRoutes />
          </main>
        </>
      )}
    </div>
  );
}

function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<PortalHome />} />
      <Route path="/search" element={<SearchResults />} />
      <Route path="/categories" element={<CategoryBrowse />} />
      <Route path="/content/:contentId" element={<ContentDetail />} />
      <Route path="/acknowledgements" element={<MyAcknowledgements />} />
      <Route path="/author" element={<AuthorWorkspace />} />
      <Route path="/author/new" element={<ContentEditor />} />
      <Route path="/author/:contentId" element={<ContentEditor />} />
      <Route path="/review" element={<ReviewQueue />} />
      <Route path="/editor/acknowledgements" element={<AcknowledgementDashboard />} />
      <Route path="/admin" element={<HealthStatusPage />} />
      <Route path="/admin/taxonomy" element={<TaxonomyAdmin />} />
      <Route path="/admin/access" element={<AccessAdmin />} />
      <Route path="/admin/audit" element={<AuditLog />} />
      <Route path="/admin/operations/health" element={<HealthStatusPage />} />
      <Route path="/admin/operations/software-assets" element={<SoftwareAssetsPage />} />
      <Route path="/admin/operations/deployments" element={<DeploymentRecordsPage />} />
      <Route path="/admin/data/backups" element={<BackupJobsPage />} />
      <Route path="/admin/data/migrations" element={<MigrationJobsPage />} />
      <Route path="/admin/project/schedules" element={<SchedulePage />} />
      <Route path="/admin/project/scope" element={<ScopePage />} />
      <Route path="/admin/project/members" element={<MembersPage />} />
      <Route path="/admin/project/risks" element={<RiskIssuePage />} />
      <Route path="/admin/project/deliverables" element={<DeliverablesPage />} />
      <Route path="/admin/project/change-requests" element={<ChangeRequestsPage />} />
    </Routes>
  );
}

function NavGroup({ title, children }: { title: string; children: ReactNode }) {
  return (
    <div className="nav-group">
      <span>{title}</span>
      {children}
    </div>
  );
}

function defaultWorkbenchRoute(roles: { canAuthor: boolean; canReview: boolean; canEdit: boolean; canAdmin: boolean; canOperate: boolean; canProject: boolean }) {
  if (roles.canOperate) return "/admin/operations/health";
  if (roles.canProject) return "/admin/project/schedules";
  if (roles.canAdmin) return "/admin/taxonomy";
  if (roles.canReview) return "/review";
  if (roles.canEdit) return "/editor/acknowledgements";
  if (roles.canAuthor) return "/author";
  return "/";
}
