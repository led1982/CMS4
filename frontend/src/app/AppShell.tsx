import { FormEvent, useEffect, useMemo, useState } from "react";
import { Link, NavLink, Route, Routes, useNavigate } from "react-router-dom";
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
import { AdminDashboard } from "../features/admin/AdminDashboard";
import { OperationsDashboard } from "../features/admin/OperationsDashboard";
import { SoftwareGovernance } from "../features/admin/SoftwareGovernance";
import { DeploymentRecords } from "../features/admin/DeploymentRecords";
import { ProjectRegistry } from "../features/admin/ProjectRegistry";

export function AppShell() {
  const [persona, setPersonaState] = useState(getPersona());
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [query, setQuery] = useState("");
  const navigate = useNavigate();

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
  const canOperate = useMemo(() => roles.some((role) => ["OPERATOR", "ADMINISTRATOR"].includes(role)), [roles]);
  const canAdmin = useMemo(() => roles.includes("ADMINISTRATOR"), [roles]);

  function onSearch(event: FormEvent) {
    event.preventDefault();
    navigate(`/search?q=${encodeURIComponent(query)}`);
  }

  return (
    <div className="app-shell">
      <header className="global-header">
        <Link className="brand" to="/">
          Markdown CMS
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
            <option value="employee">일반 사용자</option>
            <option value="author">작성자</option>
            <option value="reviewer">검수자</option>
            <option value="editor">편집자</option>
            <option value="operator">운영자</option>
            <option value="admin">관리자</option>
          </select>
        </div>
      </header>

      <nav className="primary-nav" aria-label="주요 메뉴">
        <NavLink to="/">포털</NavLink>
        <NavLink to="/categories">폴더</NavLink>
        <NavLink to="/search">검색</NavLink>
        <NavLink to="/acknowledgements">확인 내역</NavLink>
        {canAuthor && <NavLink to="/author">작성</NavLink>}
        {canReview && <NavLink to="/review">검수</NavLink>}
        {canEdit && <NavLink to="/editor/acknowledgements">편집 관리</NavLink>}
        {canOperate && <NavLink to="/admin/operations">운영</NavLink>}
        {canAdmin && <NavLink to="/admin/dashboard">관리</NavLink>}
      </nav>

      <main className="main-surface">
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
          <Route path="/admin/dashboard" element={<AdminDashboard />} />
          <Route path="/admin/taxonomy" element={<TaxonomyAdmin />} />
          <Route path="/admin/access" element={<AccessAdmin />} />
          <Route path="/admin/audit" element={<AuditLog />} />
          <Route path="/admin/operations" element={<OperationsDashboard />} />
          <Route path="/admin/governance/software" element={<SoftwareGovernance />} />
          <Route path="/admin/governance/deployments" element={<DeploymentRecords />} />
          <Route path="/admin/project" element={<ProjectRegistry />} />
          <Route path="/admin/project/:registryType" element={<ProjectRegistry />} />
        </Routes>
      </main>
    </div>
  );
}
