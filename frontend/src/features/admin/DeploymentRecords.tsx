import { FormEvent, useState } from "react";
import { ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { createDeploymentRecord, listDeploymentRecords } from "./registryApi";

export function DeploymentRecords() {
  const [message, setMessage] = useState("");
  const [error, setError] = useState<Error | null>(null);
  const deployments = useApi(listDeploymentRecords, [message]);

  async function submitDeployment(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(null);
    const formElement = event.currentTarget;
    const form = new FormData(formElement);
    try {
      await createDeploymentRecord({
        environment: String(form.get("environment")),
        sourceCommit: String(form.get("sourceCommit")),
        buildNumber: String(form.get("buildNumber")),
        artifactVersion: String(form.get("artifactVersion")),
        testResult: String(form.get("testResult")),
        approvalStatus: String(form.get("approvalStatus")),
        rollbackAvailable: form.get("rollbackAvailable") === "on"
      });
      formElement.reset();
      setMessage("배포 이력이 등록되었습니다.");
    } catch (reason) {
      setError(reason as Error);
    }
  }

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <div className="section-heading">
          <h1>배포 이력</h1>
          {message && <span className="inline-success">{message}</span>}
        </div>
        {deployments.loading && <LoadingPanel label="배포 이력을 불러오는 중" />}
        {(deployments.error || error) && <ErrorState error={(deployments.error ?? error)!} />}
        <form className="registry-form" onSubmit={submitDeployment}>
          <label>
            환경
            <select name="environment" defaultValue="TEST">
              <option value="DEV">DEV</option>
              <option value="TEST">TEST</option>
              <option value="PROD">PROD</option>
            </select>
          </label>
          <label>
            소스 커밋
            <input name="sourceCommit" required />
          </label>
          <label>
            빌드 번호
            <input name="buildNumber" required />
          </label>
          <label>
            산출물 버전
            <input name="artifactVersion" required />
          </label>
          <label>
            테스트 결과
            <select name="testResult" defaultValue="PASSED">
              <option value="PASSED">PASSED</option>
              <option value="FAILED">FAILED</option>
              <option value="NOT_RUN">NOT_RUN</option>
            </select>
          </label>
          <label>
            승인 상태
            <select name="approvalStatus" defaultValue="PENDING">
              <option value="PENDING">PENDING</option>
              <option value="APPROVED">APPROVED</option>
              <option value="REJECTED">REJECTED</option>
            </select>
          </label>
          <label className="checkbox-row">
            <input name="rollbackAvailable" type="checkbox" />
            롤백 가능
          </label>
          <button type="submit">등록</button>
        </form>
        <div className="table-list">
          {deployments.data?.map((record) => (
            <div className="table-row deployment-row" key={record.id}>
              <span>{record.environment}</span>
              <span>{record.artifactVersion}</span>
              <span>{record.buildNumber}</span>
              <span>{record.approvalStatus}</span>
              <span>{record.rollbackAvailable ? "롤백 가능" : "롤백 불가"}</span>
              <span>{record.blockedByGovernance ? "게이트 확인 필요" : "반영 가능"}</span>
              <span>{formatDate(record.deployedAt)}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
