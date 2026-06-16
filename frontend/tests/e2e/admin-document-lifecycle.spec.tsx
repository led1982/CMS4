import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { AdminDocumentListPage } from "../../src/admin/pages/AdminDocumentListPage";

describe("cms4 admin document lifecycle", () => {
  beforeEach(() => {
    localStorage.setItem("cms4.persona", "content-manager");
  });

  it("renders dense status, attachment, date, and author columns", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => [
          {
            id: "doc-1",
            folderId: "folder-hr",
            folderPath: "/인사/총무",
            title: "보안 정책 업데이트",
            slug: "security",
            summary: "정책",
            status: "PUBLISHED",
            published: true,
            hasAttachments: true,
            sortOrder: 10,
            author: "admin",
            updatedAt: new Date().toISOString(),
            publishedAt: new Date().toISOString()
          }
        ]
      })
    );

    render(
      <MemoryRouter>
        <AdminDocumentListPage />
      </MemoryRouter>
    );

    expect(await screen.findByText("보안 정책 업데이트")).toBeInTheDocument();
    expect(screen.getByText("PUBLISHED")).toBeInTheDocument();
    expect(screen.getByText("있음")).toBeInTheDocument();
    expect(screen.getByText("admin")).toBeInTheDocument();
  });

  it("blocks admin document pages for normal users", () => {
    localStorage.setItem("cms4.persona", "employee");

    render(
      <MemoryRouter>
        <AdminDocumentListPage />
      </MemoryRouter>
    );

    expect(screen.getByText("권한 없음")).toBeInTheDocument();
  });
});
