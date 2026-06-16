import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { PortalDocumentDetailPage } from "../../src/portal/pages/PortalDocumentDetailPage";
import { PortalHomePage } from "../../src/portal/pages/PortalHomePage";

describe("cms4 portal content", () => {
  it("renders search entry points and published folders on the portal home", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn((input: RequestInfo | URL) => {
        const url = String(input);
        return Promise.resolve({
          ok: true,
          status: 200,
          json: async () =>
            url.includes("/api/portal/folders")
              ? [{ folder: { id: "folder-hr", name: "인사/총무", description: "공지", documentCount: 1, path: "/인사/총무", published: true }, children: [] }]
              : { query: "", sort: "latest", total: 1, results: [{ documentId: "doc-1", title: "보안 정책 업데이트", folderPath: "/인사/총무", snippet: "보안", author: "admin", hasAttachments: true, updatedAt: new Date().toISOString(), score: 1 }] }
        });
      })
    );

    render(
      <MemoryRouter>
        <PortalHomePage />
      </MemoryRouter>
    );

    expect(await screen.findByText("사내 지식 포털")).toBeInTheDocument();
    expect(await screen.findByText("인사/총무")).toBeInTheDocument();
    expect(await screen.findByText("보안 정책 업데이트")).toBeInTheDocument();
  });

  it("renders markdown detail with attachments", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => ({
          id: "doc-1",
          folderId: "folder-hr",
          folderPath: "/인사/총무",
          title: "보안 정책 업데이트",
          summary: "정책",
          bodyMarkdown: "# 보안 정책 업데이트\n\n본문",
          tableOfContents: [{ id: "보안-정책-업데이트", title: "보안 정책 업데이트", level: 1 }],
          status: "PUBLISHED",
          author: "admin",
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          publishedAt: new Date().toISOString(),
          attachments: [{ id: "att-1", documentId: "doc-1", originalFilename: "policy.pdf", mimeType: "application/pdf", fileSizeBytes: 1024, uploadedAt: new Date().toISOString(), uploadedBy: "admin" }]
        })
      })
    );

    render(
      <MemoryRouter initialEntries={["/documents/doc-1"]}>
        <PortalDocumentDetailPage />
      </MemoryRouter>
    );

    expect(await screen.findAllByRole("heading", { name: "보안 정책 업데이트" })).not.toHaveLength(0);
    expect(screen.getByText("policy.pdf")).toBeInTheDocument();
  });
});
