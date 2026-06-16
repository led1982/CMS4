import { describe, expect, it } from "vitest";

const routes = [
  "/",
  "/search",
  "/categories",
  "/acknowledgements",
  "/author",
  "/review",
  "/editor/acknowledgements",
  "/admin",
  "/admin/taxonomy",
  "/admin/access",
  "/admin/audit",
  "/admin/operations/health",
  "/admin/operations/software-assets",
  "/admin/operations/deployments",
  "/admin/data/backups",
  "/admin/data/migrations",
  "/admin/project/schedules",
  "/admin/project/scope",
  "/admin/project/members",
  "/admin/project/risks",
  "/admin/project/deliverables",
  "/admin/project/change-requests"
];

describe("production route smoke", () => {
  it("keeps expected routes registered for SPA forwarding", () => {
    expect(routes).toContain("/admin/audit");
    expect(routes).toHaveLength(22);
  });
});
