import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { PortalSearchResultPage } from "../../src/portal/pages/PortalSearchResultPage";

describe("cms4 portal search", () => {
  it("shows search results with folder path metadata", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => ({
          query: "보안",
          sort: "relevance",
          total: 1,
          results: [{ documentId: "doc-1", title: "보안 정책 업데이트", snippet: "보안 정책", folderPath: "/인사/총무", author: "admin", hasAttachments: true, updatedAt: new Date().toISOString(), score: 5 }]
        })
      })
    );

    render(
      <MemoryRouter initialEntries={["/search?q=%EB%B3%B4%EC%95%88"]}>
        <PortalSearchResultPage />
      </MemoryRouter>
    );

    expect(await screen.findByText("보안 정책 업데이트")).toBeInTheDocument();
    expect(screen.getByText(/인사\/총무/)).toBeInTheDocument();
  });

  it("shows a distinct empty state", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => ({ query: "없음", sort: "relevance", total: 0, results: [] })
      })
    );

    render(
      <MemoryRouter initialEntries={["/search?q=none"]}>
        <PortalSearchResultPage />
      </MemoryRouter>
    );

    expect(await screen.findByText("검색 결과가 없습니다.")).toBeInTheDocument();
  });
});
