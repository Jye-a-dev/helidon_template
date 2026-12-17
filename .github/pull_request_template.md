## Mô tả thay đổi
<!-- Tóm tắt ngắn gọn tính năng mới, bugfix hoặc refactor -->

## Checklist trước khi tạo PR
- [ ] Đã chạy `npm run format` và `npm run lint` (Spotless + Checkstyle sạch 100%).
- [ ] Đã chạy `npm run type-check` và `npm run build` (pass toàn bộ unit tests).
- [ ] Đã cập nhật `src/main/resources/META-INF/openapi.yaml` cho mọi endpoint/DTO mới hoặc thay đổi.
- [ ] Đã kiểm tra `/docs` và `/docs-json` hoạt động đúng với OpenAPI 3.1.
- [ ] Không commit file `.env` hoặc thông tin nhạy cảm; giữ nguyên `.env.example`.
- [ ] Commit message tuân thủ Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `refactor:`, `test:`).
