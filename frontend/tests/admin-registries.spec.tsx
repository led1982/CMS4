import { screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { OperationsDashboard } from "../src/features/admin/OperationsDashboard";
import { SoftwareGovernance } from "../src/features/admin/SoftwareGovernance";
import { renderWithRouter } from "./test-utils";

describe("admin registry screens", () => {
  it("renders operations health, backup, and migration summaries", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn((input: RequestInfo | URL) => {
        const url = String(input);
        const body = url.includes("/health")
          ? { status: "UP", checkedAt: new Date().toISOString(), components: [{ name: "application", status: "UP", message: "ok" }] }
          : url.includes("/migrations")
            ? [{ id: "migration-1", sourceName: "초기 적재", sourceFormat: "MARKDOWN_ARCHIVE", status: "SUCCEEDED", totalCount: 1, successCount: 1, failureCount: 0, duplicateCount: 0, validationSummary: "통과", startedAt: new Date().toISOString(), requestedBy: "operator", items: [] }]
            : [{ id: "backup-1", jobType: "MANUAL_BACKUP", scope: "FULL", status: "SUCCEEDED", backupPoint: new Date().toISOString(), storageLocation: "local://backup", consistencyResult: "PASSED", requestedBy: "operator", startedAt: new Date().toISOString(), issues: [] }];
        return Promise.resolve({ ok: true, status: 200, json: async () => body });
      })
    );

    renderWithRouter(<OperationsDashboard />);

    expect(await screen.findByText("운영 점검")).toBeInTheDocument();
    expect(screen.getByText("수동 백업")).toBeInTheDocument();
    expect(await screen.findByText("application")).toBeInTheDocument();
  });

  it("renders software assets with vulnerability counts", async () => {
    vi.stubGlobal(
      "fetch",
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        json: async () => [{ id: "asset-react", name: "React", version: "18.3.1", assetType: "OPEN_SOURCE", licenseName: "MIT", usageScope: "UI", reviewStatus: "APPROVED", supportStatus: "SUPPORTED", updatedAt: new Date().toISOString(), vulnerabilities: [] }]
      })
    );

    renderWithRouter(<SoftwareGovernance />);

    expect(await screen.findByText("소프트웨어 자산·취약점")).toBeInTheDocument();
    expect(await screen.findByText("React")).toBeInTheDocument();
    expect(screen.getByText("취약점 0")).toBeInTheDocument();
  });
});
