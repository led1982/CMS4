import { NavLink } from "react-router-dom";

const links = [
  { to: "/admin/dashboard", label: "Dashboard" },
  { to: "/admin/taxonomy", label: "폴더·분류" },
  { to: "/admin/access", label: "권한" },
  { to: "/admin/audit", label: "감사" },
  { to: "/admin/operations", label: "운영 점검" },
  { to: "/admin/governance/software", label: "소프트웨어" },
  { to: "/admin/governance/deployments", label: "배포 이력" },
  { to: "/admin/project/schedules", label: "프로젝트" }
];

export function AdminNav() {
  return (
    <aside className="side-panel admin-nav" aria-label="관리자 메뉴">
      {links.map((link) => (
        <NavLink key={link.to} to={link.to}>
          {link.label}
        </NavLink>
      ))}
    </aside>
  );
}
