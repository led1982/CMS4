# OpenAPI Contract Validation

현재 계약 검증은 `backend/src/test/java/com/company/cms/contracts/`의 MockMvc 테스트가 담당한다.

확장 시 `.aiops-spec/contracts/openapi.yaml`의 경로를 기준으로 다음 그룹을 분리한다.

- `admin-content`
- `portal`
- `attachments`
- `operations`
- `data-management`
- `project-management`
- `release-governance`

`.aiops-spec/`는 reference-only 산출물이므로 구현 저장소에는 복사하지 않는다.
