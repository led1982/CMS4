import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { AdminPdfImportPage } from "../../src/admin/pages/AdminPdfImportPage";

describe("cms4 admin pdf import", () => {
  beforeEach(() => {
    localStorage.setItem("cms4.persona", "content-manager");
  });

  it("shows pdf limits, ocr exclusion, and job history", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn((input: RequestInfo | URL) => {
        const url = String(input);
        return Promise.resolve({
          ok: true,
          status: 200,
          json: async () =>
            url.includes("/folders")
              ? [{ folder: { id: "folder-ops", path: "/업무 가이드", name: "업무 가이드", published: true, documentCount: 0 }, children: [] }]
              : [{ id: "job-1", filename: "image-only.pdf", status: "FAILED", message: "OCR 제외", createdAt: new Date().toISOString() }]
        });
      })
    );

    render(
      <MemoryRouter>
        <AdminPdfImportPage />
      </MemoryRouter>
    );

    expect(await screen.findByText(/OCR은 MVP에서 제외/)).toBeInTheDocument();
    expect(await screen.findByText("image-only.pdf")).toBeInTheDocument();
  });
});
