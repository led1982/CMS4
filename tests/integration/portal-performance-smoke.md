# Portal Performance Smoke

기준 데이터가 준비된 검증 환경에서 다음 항목을 측정한다.

| Flow | Endpoint/UI | Target |
|---|---|---|
| Portal tree | `GET /api/portal/tree` | p95 2s 이하 |
| Portal search | `GET /api/portal/search?q={keyword}` | p95 3s 이하 |
| Portal document read | `GET /api/portal/documents/{documentId}` | p95 2s 이하 |
| Admin document list | `GET /api/admin/documents` | p95 2s 이하 |

측정 결과는 데이터 규모, 검색어, 동시 사용자 수, request id와 함께 기록한다.
