# Quickstart Validation

Expected smoke flow:

1. Open `http://localhost:5173`.
2. Confirm the first screen shows `사내 지식 포털`, search, root folders, and recent documents.
3. Search for `보안`; confirm only published results appear.
4. Switch persona to `Content manager`.
5. Open `/admin/documents`, create a draft, publish it, and confirm it appears in portal search.
6. Upload an attachment over 10MB and confirm a `413` error.
7. Switch persona to `Operator` and open `/admin/system-health`.

Local execution was not performed because package installation and dev servers are disallowed by the task.
