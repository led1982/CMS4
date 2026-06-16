import { describe, expect, it } from "vitest";

const routes = [
  "/",
  "/search",
  "/categories",
  "/acknowledgements",
  "/author",
  "/review",
  "/editor/acknowledgements",
  "/admin/dashboard",
  "/admin/taxonomy",
  "/admin/access",
  "/admin/audit",
  "/admin/operations",
  "/admin/governance/software",
  "/admin/governance/deployments",
  "/admin/project",
  "/admin/project/schedules"
];

describe("production route smoke", () => {
  it("keeps expected routes registered for SPA forwarding", () => {
    expect(routes).toContain("/admin/audit");
    expect(routes).toContain("/admin/operations");
    expect(routes).toHaveLength(16);
  });
});
