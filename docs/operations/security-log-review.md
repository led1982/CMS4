# Security Log Review

- API errors expose codes, user-actionable messages, and trace IDs without stack traces.
- Secret settings are masked as `********`.
- Admin APIs enforce role checks in service methods using `CmsPrincipal`.
- Audit events are recorded for folder, document, attachment, PDF import, settings, backup, and restore actions.
- Attachment downloads validate the linked document is published and inside a visible folder.
