# CMS4 Deployment

Use the root `docker-compose.yml` or `infra/docker-compose.yml` for branch preview.

```bash
docker compose -f infra/docker-compose.yml --env-file infra/.env.example up --build
```

Preview ports:

- Frontend: `http://localhost:5173`
- API: `http://localhost:8080`
- PostgreSQL: internal service `db:5432`

PostgreSQL initialization note: Docker entrypoint init scripts do not re-run when an existing database volume is present. Schema changes must be applied through Flyway migrations or by recreating the volume in non-production environments.

Operational checks:

- API health: `GET /actuator/health`
- CMS health: `GET /api/admin/system/health` with `X-CMS-User: operator`
- Logs: `docker compose logs -f api frontend db`
- Rebuild: `docker compose build api frontend`
- Restart: `docker compose restart api frontend`
