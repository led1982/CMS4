# Quickstart Smoke Checklist

## Preview

- [ ] `docker compose up --build`로 `frontend`, `api`, `db`가 기동된다.
- [ ] `http://localhost:5173`에서 포털 홈이 표시된다.
- [ ] persona를 `Author`로 변경하고 새 문서 초안을 저장한다.
- [ ] persona를 `Reviewer` 또는 `Admin`으로 변경하고 검토/발행 흐름을 확인한다.
- [ ] `Employee` persona에서 발행 문서 검색과 상세 열람이 가능하다.

## Operations

- [ ] `Operator` persona에서 `Health`, `Backups`, `Migrations`, `Software Assets`, `Deployments` 화면이 열린다.
- [ ] 백업 실행 후 `SUCCESS`와 `PASSED` 검증 결과가 표시된다.
- [ ] 이관 실행 후 total/success/failure/duplicate 카운트가 표시된다.

## Project Management

- [ ] `PM` persona에서 일정, 범위, 인력, 위험/이슈, 산출물, 변경 요청 화면이 열린다.
- [ ] 변경 요청을 등록하고 영향도 분석 후 승인/보류/반려 결정을 기록할 수 있다.

## Security

- [ ] 포털 검색은 미게시/삭제 문서를 표시하지 않는다.
- [ ] 마크다운 preview/detail에서 script와 javascript URL이 실행되지 않는다.
- [ ] 오류 화면에 stack trace, 서버 경로, connection string이 표시되지 않는다.
