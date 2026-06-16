import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { AdminDocumentEditorPage } from "../../src/admin/pages/AdminDocumentEditorPage";

describe("cms4 admin markdown editor", () => {
  beforeEach(() => {
    localStorage.setItem("cms4.persona", "content-manager");
  });

  it("renders editor, preview, and table of contents", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => [{ folder: { id: "folder-hr", path: "/인사/총무", name: "인사/총무", published: true, documentCount: 0 }, children: [] }]
      })
    );

    render(
      <MemoryRouter initialEntries={["/admin/documents/new"]}>
        <AdminDocumentEditorPage />
      </MemoryRouter>
    );

    const textarea = await screen.findByRole("textbox", { name: /Markdown/i });
    await userEvent.clear(textarea);
    await userEvent.type(textarea, "# 제목\n\n| A | B |\n| - | - |\n| 1 | 2 |");

    expect(screen.getByText("Preview")).toBeInTheDocument();
    expect(screen.getAllByText("제목")).not.toHaveLength(0);
  });
});
