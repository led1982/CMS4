import { FormEvent, useState } from "react";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { SoftwareAsset, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { addVulnerability, createSoftwareAsset, listSoftwareAssets } from "./registryApi";

export function SoftwareGovernance() {
  const [message, setMessage] = useState("");
  const [selectedAsset, setSelectedAsset] = useState<SoftwareAsset | null>(null);
  const assets = useApi(listSoftwareAssets, [message]);
  const error = assets.error;

  async function submitAsset(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    await createSoftwareAsset({
      name: String(form.get("name")),
      version: String(form.get("version")),
      assetType: String(form.get("assetType")),
      licenseName: String(form.get("licenseName")),
      usageScope: String(form.get("usageScope")),
      reviewStatus: String(form.get("reviewStatus")),
      supportStatus: "SUPPORTED"
    });
    formElement.reset();
    setMessage("소프트웨어 자산이 등록되었습니다.");
  }

  async function submitFinding(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!selectedAsset) return;
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    await addVulnerability(selectedAsset.id, {
      externalId: String(form.get("externalId")),
      severity: String(form.get("severity")),
      impactScope: String(form.get("impactScope")),
      actionPlan: String(form.get("actionPlan")),
      status: String(form.get("status"))
    });
    formElement.reset();
    setMessage("취약점 조치 항목이 등록되었습니다.");
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <div className="section-heading">
          <h1>소프트웨어 자산·취약점</h1>
          {message && <span className="inline-success">{message}</span>}
        </div>
        {assets.loading && <LoadingPanel label="자산 목록을 불러오는 중" />}
        {error && <ErrorState error={error} />}
        <div className="admin-grid">
          <form onSubmit={submitAsset}>
            <h2>자산 등록</h2>
            <label>
              이름
              <input name="name" required />
            </label>
            <label>
              버전
              <input name="version" required />
            </label>
            <label>
              유형
              <select name="assetType" defaultValue="OPEN_SOURCE">
                <option value="OPEN_SOURCE">OPEN_SOURCE</option>
                <option value="COMMERCIAL">COMMERCIAL</option>
                <option value="CLOUD_SERVICE">CLOUD_SERVICE</option>
                <option value="DEVELOPMENT_TOOL">DEVELOPMENT_TOOL</option>
              </select>
            </label>
            <label>
              라이선스
              <input name="licenseName" required />
            </label>
            <label>
              사용 범위
              <input name="usageScope" required />
            </label>
            <label>
              검토 상태
              <select name="reviewStatus" defaultValue="APPROVED">
                <option value="APPROVED">APPROVED</option>
                <option value="CONDITIONALLY_APPROVED">CONDITIONALLY_APPROVED</option>
                <option value="RESTRICTED">RESTRICTED</option>
                <option value="PROHIBITED">PROHIBITED</option>
              </select>
            </label>
            <button type="submit">등록</button>
          </form>
          <form onSubmit={submitFinding}>
            <h2>취약점 등록</h2>
            <label>
              대상 자산
              <select value={selectedAsset?.id ?? ""} onChange={(event) => setSelectedAsset(assets.data?.find((asset) => asset.id === event.target.value) ?? null)} required>
                <option value="">선택</option>
                {assets.data?.map((asset) => (
                  <option key={asset.id} value={asset.id}>
                    {asset.name}
                  </option>
                ))}
              </select>
            </label>
            <label>
              식별자
              <input name="externalId" required />
            </label>
            <label>
              심각도
              <select name="severity" defaultValue="MEDIUM">
                <option value="LOW">LOW</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HIGH">HIGH</option>
                <option value="CRITICAL">CRITICAL</option>
              </select>
            </label>
            <label>
              영향 범위
              <input name="impactScope" required />
            </label>
            <label>
              조치 계획
              <input name="actionPlan" required />
            </label>
            <label>
              상태
              <select name="status" defaultValue="OPEN">
                <option value="OPEN">OPEN</option>
                <option value="MITIGATING">MITIGATING</option>
                <option value="RESOLVED">RESOLVED</option>
                <option value="ACCEPTED_RISK">ACCEPTED_RISK</option>
              </select>
            </label>
            <button type="submit">등록</button>
          </form>
        </div>
        <h2>자산 목록</h2>
        <div className="table-list">
          {assets.data?.map((asset) => (
            <div className="table-row governance-row" key={asset.id}>
              <span>{asset.name}</span>
              <span>{asset.version}</span>
              <span>{asset.licenseName}</span>
              <span className={`badge review-${asset.reviewStatus.toLowerCase().replace("_", "-")}`}>{asset.reviewStatus}</span>
              <span>취약점 {asset.vulnerabilities.length}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
