# RFP 요구사항 추적 요약

| 범위 | 구현 근거 |
| --- | --- |
| 콘텐츠 작성·검수·발행 | `/api/v1/content`, 작성 화면, 검수 대기, 발행 워크플로 |
| 포털 탐색·검색·열람 | 포털 홈, 폴더 탐색, 검색 결과, 문서 상세 |
| 첨부파일 | 첨부 등록, 다운로드 토큰, MIME·크기 검증 |
| 운영 점검·감사·백업·이관 | `/api/ops/health`, `/api/ops/audit-logs`, `/api/ops/backups`, `/api/ops/migrations` |
| 프로젝트 수행 관리 | `/api/admin/project/{registryType}` 대장과 검증 규칙 |
| 배포·라이선스·취약점 | `/api/admin/software-assets`, `/api/admin/deployment-records` |
