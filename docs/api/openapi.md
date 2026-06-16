# CMS4 API Contract Summary

The implemented MVP exposes the task-contract namespaces:

- `GET /api/portal/folders`
- `GET /api/portal/folders/{folderId}/children`
- `GET /api/portal/documents/{documentId}`
- `GET /api/portal/attachments/{attachmentId}/download`
- `GET /api/portal/search?q=&sort=`
- `GET|POST|PATCH|DELETE /api/admin/folders`
- `GET|POST|PATCH|DELETE /api/admin/documents`
- `POST /api/admin/documents/{documentId}/publish`
- `POST /api/admin/documents/{documentId}/unpublish`
- `GET|POST /api/admin/documents/{documentId}/attachments`
- `GET|DELETE /api/admin/attachments`
- `GET|POST /api/admin/pdf-imports`
- `GET /api/admin/system/health`
- `GET|PATCH /api/admin/settings`
- `GET /api/admin/audit-logs`
- `GET|POST /api/admin/backups`
- `POST /api/admin/backups/{backupId}/restore`

Errors use `code`, `message`, optional `fieldErrors`, and `traceId`. Admin endpoints accept the development header `X-CMS-User` with `employee`, `content-manager`, `operator`, or `admin`.
