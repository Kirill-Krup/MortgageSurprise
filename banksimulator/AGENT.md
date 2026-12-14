# 🤖 AGENT.md — Service Specification for `banksimulator`

> Concise specification and architectural context for AI agents and engineers working on **`banksimulator`**.
> **Rule:** Never touch `credit_scoring_service/` when working on `banksimulator`, and always edit shared DTOs in `common-lib/` rather than duplicating them here.

---

## 📌 1. Service Overview & Boundaries

`banksimulator` is a standalone Spring Boot microservice (`Java 25`, `Spring Boot 4.2.0`) simulating an external banking blacklist and trust-score bureau.

- **Default Port:** `8082` (`SERVER_PORT`)
- **Database:** Shared PostgreSQL instance, isolated schema `currentSchema=banksimulator` (Flyway: `src/main/resources/db/migration/V1__init_schema.sql`)
- **Shared Contracts:** `com.surprise:common-lib` (`com.surprise.common.dto.simulator.*`)

---

## 🏛 2. Scoring Model & Business Invariants

Configured via `TrustProperties` (`trust.*` in `application.yaml`):

| Parameter | Default | Description |
|---|---|---|
| `trust.default-initial-score` | `700` | Initial `trustScore` for new / unknown subjects |
| `trust.blacklist-threshold` | `300` | Subject is blacklisted if `trustScore < 300` OR `hardBlock == true` |
| `MEDIUM_RISK_THRESHOLD` | `600` | `RiskLevel`: `HIGH` (`hardBlock` or `< 300`), `MEDIUM` (`300..599`), `LOW` (`>= 600`) |
| `trust.hmac-secret` | env `DOC_HMAC_SECRET` | Secret key for `HmacSHA256` document hashing |

### Core Invariants
1. **Score Bounds:** `trustScore` is strictly clamped to `[0, 1000]` (`Subject.MIN_TRUST_SCORE` .. `Subject.MAX_TRUST_SCORE`).
2. **Document Privacy (HMAC-SHA256):** Raw document numbers are never stored. `DocumentHashServiceImpl` strips whitespace/hyphens (`[\s-]+`), uppercases, and computes `HmacSHA256` hex using `trust.hmac-secret`.
3. **Event Idempotency:** `POST /api/v1/events` deduplicates by `eventKey` (`trust_event.event_key` UNIQUE). Re-sending the same `eventKey` returns the previously stored `TrustEventResponse` without modifying `trustScore`.
4. **Lazy Subject Creation:** If `POST /api/v1/events` receives an unknown `documentHash`, it automatically creates a `Subject` (`trustScore = 700`, `hardBlock = false`) with a `PASSPORT` `SubjectDocument`.
5. **Automatic Hard-Block Policy (`TrustEventServiceImpl`):**
   - `HARD_BLOCK_MANUAL`, `FRAUD_SUSPECTED`, `BANKRUPTCY` → sets `hardBlock = true` (preserving existing `blockReason` if non-blank, otherwise `eventType.name()`).
   - `HARD_UNBLOCK_MANUAL` → clears `hardBlock = false` and `blockReason = null`.
6. **Optimistic Locking:** `Subject` uses `@Version`; concurrent updates return `409 Conflict` via `GlobalExceptionHandler`.
7. **Clean Blacklist Fallback:** `POST /api/v1/blacklist/check` returns `blacklisted=false, trustScore=700, riskLevel=LOW, hardBlock=false` when a subject is not found in DB.

---

## 📡 3. REST API Endpoints

### Blacklist Check (`BlacklistCheckController` — `/api/v1/blacklist`)
- `POST /api/v1/blacklist/check`
  - Accepts `BlacklistCheckRequest` (`documentType`, `documentHash`, `documentNumber`).
  - Uses `documentHash` directly if non-blank; otherwise hashes `documentNumber` via `DocumentHashService`. Throws `400 Bad Request` if both are blank.
  - Returns `BlacklistCheckResponse` (`blacklisted`, `trustScore`, `riskLevel`, `hardBlock`, `reasons`).

### Trust Events (`TrustEventController` — `/api/v1/events`)
- `POST /api/v1/events` → `201 Created`
  - Accepts `RegisterEventRequest`. Uses explicit `delta` if provided, otherwise looks up `trust.rules[eventType]`.
  - Default `trust.rules`: `PAYMENT_ON_TIME (+15)`, `PAYMENT_DELAY (-20)`, `OVERDUE_30_DAYS (-50)`, `OVERDUE_60_DAYS (-100)`, `OVERDUE_90_DAYS (-200)`, `LOAN_CLOSED (+50)`.

### Subjects Management (`SubjectController` — `/api/v1/subjects`)
- `GET /api/v1/subjects?page=0&size=20` — Paginated list of `SubjectResponse`.
- `GET /api/v1/subjects/{id}` — Subject by UUID.
- `GET /api/v1/subjects/by-document/{documentHash}` — Subject by document hash.
- `POST /api/v1/subjects` → `201 Created` — Create subject (`CreateSubjectRequest`).
- `POST /api/v1/subjects/{id}/documents` — Attach document (`AddDocumentRequest`).
- `POST /api/v1/subjects/{id}/hard-block` — Apply manual hard block (`HardBlockRequest`).
- `POST /api/v1/subjects/{id}/unblock` — Clear hard block.
- `DELETE /api/v1/subjects/{id}` → `204 No Content` — Delete subject.

---

## 🗄 4. Database Schema (`V1__init_schema.sql`)

- `subject`: `id (UUID)`, `trust_score (0..1000)`, `hard_block`, `block_reason`, `version`, `created_at`, `updated_at`.
- `subject_document`: `id (UUID)`, `subject_id (FK -> subject ON DELETE CASCADE)`, `document_type`, `document_hash (UNIQUE)`, `created_at`.
- `trust_event`: `id (UUID)`, `subject_id (FK -> subject ON DELETE RESTRICT)`, `event_key (UNIQUE)`, `event_type`, `delta`, `score_after (0..1000)`, `source`, `details (JSONB)`, `occurred_at`, `created_at`.

---

## 🔐 5. Security & Error Handling

- **Security (`SecurityConfig.java`):**
  - Enabled by default (`app.security.enabled=true`; disabled when `false` via `NoSecurityConfig`).
  - `permitAll`: `/api/v1/blacklist/**`, `/api/v1/events/**`, `/api/v1/subjects/**`, `/actuator/**`, `/v3/api-docs/**`, `/swagger-ui/**`.
  - `/api/v1/admin/**` requires `ROLE_ADMIN` (HTTP Basic, in-memory `admin` / `admin`).
- **Error Format (`GlobalExceptionHandler.java`):**
  - Returns `ErrorResponse` (`status`, `error`, `message`, `details`, `timestamp`).
  - `EntityNotFoundException` → `404`, validation / `IllegalArgumentException` → `400`, `DataIntegrityViolationException` / `OptimisticLockingFailureException` → `409`.

---

## 🚀 6. Build & Tests

```powershell
cd banksimulator
.\gradlew.bat test        # Unit + Testcontainers PostgreSQL integration tests
.\gradlew.bat bootJar     # Build executable JAR
```
