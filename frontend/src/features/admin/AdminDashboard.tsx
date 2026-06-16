import { Link } from "react-router-dom";
import { EmptyState, ErrorState, LoadingPanel } from "../../components/StatePanel";
import { formatDate, useApi } from "../../services/apiClient";
import { AdminNav } from "./AdminNav";
import { getHealth, listBackups, listDeploymentRecords, listProjectRegistry, listSoftwareAssets } from "./registryApi";

export function AdminDashboard() {
  const health = useApi(getHealth, []);
  const backups = useApi(listBackups, []);
  const assets = useApi(listSoftwareAssets, []);
  const deployments = useApi(listDeploymentRecords, []);
  const risks = useApi(() => listProjectRegistry("risks"), []);
  const loading = health.loading || backups.loading || assets.loading || deployments.loading || risks.loading;
  const error = health.error ?? backups.error ?? assets.error ?? deployments.error ?? risks.error;
  const blockedDeployments = deployments.data?.filter((record) => record.blockedByGovernance).length ?? 0;
  const openFindings = assets.data?.flatMap((asset) => asset.vulnerabilities).filter((finding) => !["RESOLVED", "ACCEPTED_RISK"].includes(finding.status)).length ?? 0;

  return (
    <div className="page-layout with-sidebar">
      <AdminNav />
      <section>
        <div className="section-heading">
          <h1>관리 Dashboard</h1>
          <Link className="button-link" to="/author/new">
            문서 작성
          </Link>
        </div>
        {loading && <LoadingPanel label="관리 지표를 불러오는 중" />}
        {error && <ErrorState error={error} />}
        <div className="metric-grid">
          <div>
            <span>서비스 상태</span>
            <strong>{health.data?.status ?? "-"}</strong>
            <small>{formatDate(health.data?.checkedAt)}</small>
          </div>
          <div>
            <span>최근 백업</span>
            <strong>{backups.data?.[0]?.status ?? "-"}</strong>
            <small>{backups.data?.[0]?.consistencyResult ?? "NOT_CHECKED"}</small>
          </div>
          <div>
            <span>미해결 취약점</span>
            <strong>{openFindings}</strong>
            <small>라이선스·취약점 검토 대상</small>
          </div>
          <div>
            <span>배포 차단</span>
            <strong>{blockedDeployments}</strong>
            <small>운영 반영 전 확인</small>
          </div>
        </div>
        <div className="page-grid">
          <section>
            <div className="section-heading">
              <h2>운영 상태</h2>
              <Link to="/admin/operations">자세히</Link>
            </div>
            <div className="table-list">
              {health.data?.components.map((component) => (
                <div className="content-row" key={component.name}>
                  <span>{component.name}</span>
                  <span className={`badge health-${component.status.toLowerCase()}`}>{component.status}</span>
                </div>
              ))}
            </div>
          </section>
          <section>
            <div className="section-heading">
              <h2>프로젝트 위험·이슈</h2>
              <Link to="/admin/project/risks">대장 보기</Link>
            </div>
            {!risks.data?.length ? (
              <EmptyState title="등록된 위험·이슈가 없습니다" />
            ) : (
              <div className="table-list">
                {risks.data.slice(0, 4).map((item) => (
                  <div className="content-row" key={item.id}>
                    <span>{item.title}</span>
                    <span className="badge status-in-review">{item.status}</span>
                  </div>
                ))}
              </div>
            )}
          </section>
        </div>
      </section>
    </div>
  );
}
