# AI Agent & Engineering Rules — Helidon SE 4 + Java 21

## 1. Core Stack & Runtime
- Target **Java 21 LTS** (`.java-version` = `21`) and **Helidon SE 4** (`io.helidon:helidon-bom:4.5.8`) powered by Java 21 **Virtual Threads**.
- Use `io.helidon.webserver`, `io.helidon.http.media:helidon-http-media-jackson`, `io.helidon.openapi`, and `io.helidon.integrations.openapi-ui`.
- **Forbidden**: Any `javax.*` packages, Jakarta EE / MicroProfile CDI bloat, legacy Swagger 1.x/2.x annotations, or blocking platform-thread pools when Virtual Threads handle concurrency natively.

## 2. Package-by-Feature Architecture
- Keep `src/main/java/com/template/helidon/Main.java` thin (logging bridge, `EnvConfig.load()`, `ServerApp.buildServer(...)`, shutdown hook). Never build a monolithic `Main.java`.
- Keep server wiring in `ServerApp.java` and fail-fast `.env` validation in `config/EnvConfig.java`.
- Place cross-cutting concerns in `common/`: `ApiResponse<T>` record (`{ success, data, message, timestamp }`), `ApiException`, `GlobalErrorHandler`, `RequestIdFilter`, `SecurityHeadersFilter`, `RateLimitFilter`, `RequestLoggingFilter`, and `JsonLogLayout`.
- Isolate features under `modules/<feature>/` (`controllers/`, `services/`, `dto/`, `models/`). Controllers only parse/validate HTTP input and delegate business logic to services.

## 3. DTOs, Validation & Error Handling
- Model all DTOs, responses, and domain records with immutable Java `record` types.
- Validate request payloads explicitly (e.g. `validated()` on DTO records) and throw `ApiException.badRequest(...)` or `ApiException.notFound(...)`.
- Never return raw stack traces or ad-hoc error JSON; route all errors through `GlobalErrorHandler` returning `ApiResponse.error(...)`.

## 4. Mandatory OpenAPI 3.0.3 Contract Sync
- Every new or modified endpoint, query/path param, DTO schema, status code, or auth rule MUST be updated in `src/main/resources/META-INF/openapi.yaml` (`openapi: 3.0.3`, required by `smallrye-open-api-ui` 3.3.4) in the same change.
- Preserve the `BearerAuth` JWT security scheme (`http` / `bearer` / `JWT`) in `components.securitySchemes`.
- Verify `/docs` (Swagger UI) and `/docs-json` (OpenAPI 3.0.3 JSON) after every API change.

## 5. Security, Logging & Config Hygiene
- Keep CORS (`CORS_ORIGIN`), security headers, sliding-window rate limiting, and `X-Request-ID` MDC JSON logging active on all routes.
- Preserve `PORT=3000` in `.env` and `.env.example`; never commit `.env` or secrets.

## 6. Quality Gates & Verification
- Always run `npm run format`, `npm run type-check`, `npm run lint` (Spotless + Checkstyle), and `npm run build` (`-Xlint:all -Werror` + JUnit 5) before committing.
- Follow Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `refactor:`, `test:`) enforced by Commitlint + Husky.
