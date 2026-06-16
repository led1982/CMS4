# CMS 배포 기준

- 브랜치 프리뷰는 루트 `docker-compose.yml`의 `frontend`와 `api` 서비스로 실행한다.
- 프론트엔드는 `http://localhost:5173`, API는 `http://localhost:8080`에 게시된다.
- 운영 반영 전 배포 이력에는 소스 커밋, 빌드 번호, 산출물 버전, 테스트 결과, 승인 상태, 롤백 가능 여부를 기록한다.
- `PROHIBITED` 또는 `RESTRICTED` 라이선스, 미해결 `HIGH`/`CRITICAL` 취약점이 있으면 승인된 배포 이력 등록을 차단한다.
