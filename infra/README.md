# CMS Preview Infrastructure

## Branch Preview

`docker-compose.yml` starts:

- `frontend` on `http://localhost:5173`
- `api` on `http://localhost:8080`
- `db` as PostgreSQL 16
- `cms_file_data` as local file-storage preview volume

## Build/Test Gate

운영 반영 대상은 다음 기준을 통과해야 한다.

- Backend tests: `gradle :backend:test`
- Frontend tests: `cd frontend && npm test`
- Migration review: `infra/db/migrations/` 변경 검토
- Contract smoke: `/api/health/live`, `/api/portal/search`, `/api/admin/documents`, `/api/admin/backups`, `/api/admin/change-requests`
- Release governance: `/api/admin/software-assets` 항목 중 `PROHIBITED` 또는 `CRITICAL`이 없어야 한다.
- Deployment record: `/api/admin/deployments`에 source commit, build number, artifact version, target environment, approver, rollback availability를 남긴다.

## Backup/Restore Gate

- 백업은 `DATABASE`, `FILE_STORAGE`, `DATABASE_AND_FILE_STORAGE` 범위를 구분한다.
- 복구는 `verificationResult=PASSED`가 될 때만 성공으로 판단한다.
- 부분 실패는 `PARTIAL_FAILED`로 기록하고 복구 가능한 범위를 분리한다.
