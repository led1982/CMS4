import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { AdminSystemHealthPage } from "../../src/admin/pages/AdminSystemHealthPage";

describe("cms4 admin operations", () => {
  beforeEach(() => {
    localStorage.setItem("cms4.persona", "operator");
  });

  it("renders health states and masked settings", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn((input: RequestInfo | URL) => {
        const url = String(input);
        return Promise.resolve({
          ok: true,
          status: 200,
          json: async () =>
            url.includes("/settings")
              ? [{ key: "security.secretToken", value: "********", secret: true, updatedAt: new Date().toISOString(), updatedBy: "seed" }]
              : { api: "NORMAL", database: "NORMAL", fileStorage: "NORMAL", searchIndex: "NORMAL", recentErrors: "NONE", checkedAt: new Date().toISOString() }
        });
      })
    );

    render(
      <MemoryRouter>
        <AdminSystemHealthPage />
      </MemoryRouter>
    );

    expect(await screen.findByText("API")).toBeInTheDocument();
    expect(await screen.findByText("security.secretToken")).toBeInTheDocument();
    expect(screen.getByText("********")).toBeInTheDocument();
  });
});
