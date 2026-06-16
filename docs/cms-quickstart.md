# CMS Quickstart

This repository contains an internal Markdown CMS preview with a React portal/admin UI, Java 17 Spring Boot REST API, PostgreSQL migrations, and Docker preview stack.

## Preview

Run the preview stack with Docker Compose:

```bash
docker compose up --build
```

Open `http://localhost:5173`. The frontend proxies API requests to the `api` service. The API is also published at `http://localhost:8080`.

Development personas are selected from the header:

- `Employee`: portal search, content detail, attachments, acknowledgements
- `Author`: draft creation and submission
- `Reviewer`: review queue, approve/reject, publish
- `Editor`: acknowledgement dashboard
- `Admin`: taxonomy, access governance, audit log, content/operations/project administration
- `Operator`: health, backup, migration, software assets, deployment records
- `PM`: schedules, scope, staffing, risks/issues, deliverables, change requests

## Database

PostgreSQL migrations live in `infra/db/migrations`.

The Docker image sets `SPRING_FLYWAY_ENABLED=true` and applies those migrations on startup. PostgreSQL only runs init scripts for a fresh volume; if an existing `cms_db_data` volume is present, Flyway is the migration mechanism and the database entrypoint will not replay initial scripts.

## Operations

- Public health: `GET http://localhost:8080/api/health/live`
- Detailed health: `GET http://localhost:8080/api/admin/health/detail` with `X-CMS-User: operator`
- Logs: `docker compose logs -f api frontend db`
- Rebuild images: `docker compose build --no-cache api frontend`
- Restart services: `docker compose restart api frontend`
- Manual backup record: `POST http://localhost:8080/api/admin/backups` with `{"targetScope":"DATABASE_AND_FILE_STORAGE"}`
- Restore record: `POST http://localhost:8080/api/admin/restores` with a `backupJobId`
- Database dump for local rehearsal: `docker compose exec db pg_dump -U cms cms > cms-backup.sql`
- Database restore rehearsal: `cat cms-backup.sql | docker compose exec -T db psql -U cms cms`

## Contract Smoke

- Portal tree: `GET /api/portal/tree`
- Portal search: `GET /api/portal/search?q=Security`
- Admin document list: `GET /api/admin/documents`
- Migration list: `GET /api/admin/migrations`
- Software assets: `GET /api/admin/software-assets`
- Change requests: `GET /api/admin/change-requests`

Attachment metadata is stored by the API. The MVP uses generated storage references; production should replace this with approved object or document storage while retaining the authorization checks in the API.
