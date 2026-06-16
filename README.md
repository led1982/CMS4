# CMS4

마크다운 기반 CMS preview 구현입니다. 포털 열람, 관리자 작성/검토/발행, 첨부파일 메타데이터, 감사, 백업/이관, 소프트웨어/배포 거버넌스, 프로젝트 관리 화면을 포함합니다.

## Structure

- `backend/`: Java 17 / Spring Boot REST API with controller, service, repository, domain, DTO, and security layers
- `frontend/`: React TypeScript portal, authoring, review, operations, project management, and admin UI
- `infra/db/migrations/`: PostgreSQL schema and search migrations
- `docs/cms-quickstart.md`: preview, validation, backup, restore, migration, and operations notes

## Branch Preview

```bash
docker compose up --build
```

Open `http://localhost:5173`. The API is published at `http://localhost:8080`.

The UI header includes a development persona selector for Employee, Author, Reviewer, Editor, Admin, Operator, and PM workflows.

## Key API Routes

- Portal: `/api/v1/portal/home`, `/api/v1/content`, plus contract routes `/api/portal/tree`, `/api/portal/search`, `/api/portal/documents/{documentId}`
- Admin content: `/api/admin/folders`, `/api/admin/documents`
- Operations/data: `/api/health/live`, `/api/admin/health/detail`, `/api/admin/backups`, `/api/admin/migrations`
- Release governance: `/api/admin/software-assets`, `/api/admin/deployments`
- Project management: `/api/admin/project-schedules`, `/api/admin/scope-requirements`, `/api/admin/change-requests`

## Validation

Dependency installation is intentionally not required for this branch preview handoff. When dependencies are available:

```bash
gradle :backend:test
cd frontend && npm test
```
