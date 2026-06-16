import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it } from "vitest";
import { AdminSystemHealthPage } from "../../src/admin/pages/AdminSystemHealthPage";

describe("cms4 admin access control", () => {
  it("shows forbidden state for normal portal users", () => {
    localStorage.setItem("cms4.persona", "employee");

    render(
      <MemoryRouter>
        <AdminSystemHealthPage />
      </MemoryRouter>
    );

    expect(screen.getByText("권한 없음")).toBeInTheDocument();
  });
});
