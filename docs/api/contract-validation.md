# Contract Validation

Manual validation checklist:

- Portal read endpoints return only `PUBLISHED` documents in published folders.
- Direct portal detail access to draft/unpublished/deleted documents returns `404`.
- Admin endpoints return `403` for `X-CMS-User: employee`.
- File policy violations return `413 PAYLOAD_TOO_LARGE` or `415 UNSUPPORTED_MEDIA_TYPE`.
- PDF import creates a draft for text-based PDFs and returns a failed job for image-only OCR cases.
- Settings mask secret values in admin responses.

Automated coverage was added as MockMvc contract/integration tests in the `cms4` package.
