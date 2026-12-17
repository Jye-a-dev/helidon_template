# Helidon SE 4 Template (Java 21 + Virtual Threads)

Template REST API chuẩn production xây dựng trên **Helidon SE 4.5.8** và **Java 21 LTS (Virtual Threads)** theo kiến trúc **Package-by-Feature**, tích hợp sẵn OpenAPI 3.0.3 (`/docs`, `/docs-json`), bảo mật HTTP, Rate Limiting, CORS, Structured JSON Logging và bộ công cụ chuẩn hóa code cho cả solo lẫn team.

## Stack & Phiên bản chính

| Thành phần | Công nghệ / Artifact | Phiên bản |
| --- | --- | --- |
| Runtime | Java LTS (Virtual Threads) | `21` |
| Framework | `io.helidon:helidon-bom` (Helidon SE 4) | `4.5.8` |
| JSON Media | `io.helidon.http.media:helidon-http-media-jackson` | `4.5.8` |
| OpenAPI & UI | `helidon-openapi` + `helidon-integrations-openapi-ui` | `4.5.8` |
| Env Loader | `io.github.cdimascio:dotenv-java` | `3.3.0` |
| Logging | `helidon-logging-slf4j` + `slf4j` (`2.0.17`) + `logback-classic` (`1.5.18`) | JSON + `X-Request-ID` |
| Formatter & Lint | `spotless-maven-plugin` (`3.12.0`) + `maven-checkstyle-plugin` (`3.6.0`) + `checkstyle` (`14.5.0`) | Chuẩn Palantir |
| Git Hooks & Commit | `husky` (`9.1.7`) + `lint-staged` (`17.7.0`) + `@commitlint/cli` (`21.3.0`) | Conventional Commits |
| Build Tool | Maven Wrapper (`./mvnw` / `mvnw.cmd`) | `3.10.2` |

## Quick Start

```bash
# 1. Cài đặt devDependencies (Husky, Commitlint, lint-staged)
npm install

# 2. Tạo file cấu hình môi trường (nếu chưa có)
cp .env.example .env

# 3. Chạy development server (tự động nhận JDK 21)
npm run dev
```

Sau khi khởi động, server lắng nghe tại `http://0.0.0.0:3000`:
- Health check: `http://localhost:3000/api/health`
- Swagger UI: `http://localhost:3000/docs`
- OpenAPI 3.0.3 JSON: `http://localhost:3000/docs-json`
- Example CRUD API: `http://localhost:3000/api/examples`

## Biến môi trường (`.env`)

| Biến | Mặc định | Mô tả |
| --- | --- | --- |
| `APP_ENV` | `development` | Môi trường chạy (`development`, `test`, `staging`, `production`) |
| `PORT` | `3000` | Cổng HTTP server (biến môi trường OS luôn ưu tiên hơn `.env`) |
| `APP_URL` | `http://localhost:3000` | URL gốc của ứng dụng |
| `API_PREFIX` | `/api` | Tiền tố cho các route API |
| `SWAGGER_PATH` | `/docs` | Đường dẫn phục vụ Swagger UI |
| `CORS_ORIGIN` | `*` | Danh sách origin cho phép (`*` hoặc phân tách bằng dấu phẩy) |
| `RATE_LIMIT_MAX` | `100` | (Tùy chọn) Số request tối đa trong mỗi cửa sổ trượt |
| `RATE_LIMIT_WINDOW_MS` | `60000` | (Tùy chọn) Thời lượng cửa sổ rate limit tính theo ms |

## Cấu trúc thư mục & Phân tầng

```text
helidon_template/
├── src/main/java/com/template/helidon/
│   ├── Main.java                       # Entrypoint mỏng: SLF4J bridge, EnvConfig, shutdown hook
│   ├── ServerApp.java                  # Khởi tạo WebServer, CORS, OpenAPI, filters & routing
│   ├── config/EnvConfig.java           # Đọc & validate .env fail-fast ngay lúc khởi động
│   ├── common/
│   │   ├── exception/                  # ApiException & GlobalErrorHandler chuẩn JSON
│   │   ├── filter/                     # RequestId, SecurityHeaders, RateLimit, RequestLogging
│   │   ├── logging/JsonLogLayout.java  # Logback JSON formatter gắn requestId từ MDC
│   │   ├── openapi/OpenApiJsonHandler.java # Phục vụ /docs-json chuẩn OpenAPI 3.1 JSON
│   │   └── response/ApiResponse.java   # Record chuẩn { success, data, message, timestamp }
│   └── modules/
│       ├── health/HealthRoutes.java    # GET /api/health (kiểm tra trạng thái & virtualThread)
│       └── example/                    # Feature CRUD mẫu (controllers, services, dto, models)
├── src/main/resources/
│   ├── META-INF/openapi.yaml           # Đặc tả OpenAPI 3.1.0 + BearerAuth JWT
│   └── logback.xml                     # Cấu hình structured JSON logging
├── scripts/run.mjs                     # Wrapper cross-platform tự tìm JDK 21 & Maven Wrapper
├── checkstyle.xml                      # Bộ quy tắc Checkstyle 14.5.0
├── commitlint.config.mjs               # Kiểm tra Conventional Commits
└── pom.xml                             # Cấu hình Maven, Spotless, Checkstyle, Shade uber-jar
```

## NPM Scripts

| Lệnh | Tác dụng |
| --- | --- |
| `npm run dev` | Biên dịch và chạy trực tiếp server ở chế độ dev (`exec:java`) |
| `npm run build` | Biên dịch, chạy JUnit 5 tests và đóng gói uber-jar `target/helidon-template.jar` |
| `npm run start` | Chạy file `target/helidon-template.jar` (tự build nếu chưa tồn tại) |
| `npm run type-check` | Kiểm tra biên dịch chặt với `-Xlint:all -Werror` (`mvnw test-compile`) |
| `npm run lint` | Kiểm tra format Spotless & quy tắc Checkstyle (`spotless:check checkstyle:check`) |
| `npm run format` | Tự động định dạng code Java theo chuẩn Palantir (`spotless:apply`) |

## Quy ước Git Commit

Dự án áp dụng **Conventional Commits** qua Husky + Commitlint:
- `feat: ...` — thêm tính năng mới
- `fix: ...` — sửa lỗi
- `docs: ...` — cập nhật tài liệu / OpenAPI
- `refactor: ...` — tái cấu trúc code không đổi hành vi
- `test: ...` — bổ sung hoặc sửa unit/integration tests
- `chore: ...` — cấu hình build, dependencies, tooling
