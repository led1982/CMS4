# Markdown CMS

Markdown-based CMS for administrator authoring, review, publication, portal discovery, attachments, operations checks, project registries, and deployment/software governance.

## Structure

- `backend/`: Java 17 Spring Boot REST API with controller, service, repository, domain, DTO, and security layers
- `frontend/`: React TypeScript portal, authoring, review, editor, operations, governance, and admin UI
- `infra/db/migrations/`: PostgreSQL schema and search migrations
- `docs/`: preview, validation, backup, restore, deployment, security, and operations notes

## Branch Preview

```bash
docker compose up --build
```

Open `http://localhost:5173`. The API is published at `http://localhost:8080`.

The UI header includes a development persona selector for user, author, reviewer, editor, operator, and admin workflows.
