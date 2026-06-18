# Backup And Restore Runbook

1. Create a PostgreSQL dump and upload-volume snapshot in the same maintenance window.
2. Record the dump path, upload snapshot path, document count, attachment count, and checksum sample in `backup_histories`.
3. Restore into an isolated database first.
4. Verify folders, documents, attachments, and search visibility before switching traffic.
5. Rebuild search indexes after restore if `search_indexes` is stale.

MVP UI support is available at `/admin/backup-restore`. It records backup and restore dry-run history through `/api/admin/backups`.
