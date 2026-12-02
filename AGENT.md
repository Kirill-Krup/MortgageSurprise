# 🤖 AGENT.md — Project Context & Architectural Guidelines for MortgageSurprise

> This document is designed for AI agents and software engineers working across the **MortgageSurprise** monorepo. It describes the multi-service architecture, domain rules, frontend/UI testing conventions, and build/test commands.

---

## 📌 1. Monorepo Structure & Services

| Module / Directory | Role | Tech Stack | Spec |
|---|---|---|---|
| `mortgagesurprise/` | Core banking backend (mortgages, microloans, scenarios, PDF export, A/B tests, audit) + QA test suite | Java 25, Spring Boot 4.1.2, Kotlin 2.3.0 (tests), Flyway, OpenTelemetry | [mortgagesurprise/AGENT.md](mortgagesurprise/AGENT.md) |
| `frontend/` | Single-page web application (calculators, bank offers, scenarios, profile, admin panel) | React 19, TypeScript 5.7, Vite, Tailwind CSS | — |
| `credit_scoring_service/` | Microservice evaluating loan applications against configurable scoring rules (age, city, country, gender) | Java 25, Spring Boot | — |
| `banksimulator/` | Microservice simulating external bank blacklist & trust-score verification (port `8082`) | Java 25, Spring Boot 4.2.0, Flyway | [banksimulator/AGENT.md](banksimulator/AGENT.md) |
| `common-lib/` | Shared DTO contracts (`com.surprise.common.dto.scoring.*`, `com.surprise.common.dto.simulator.*`) | Java 25 | [common-lib/AGENT.md](common-lib/AGENT.md) |
| `grafana/`, `prometheus.yml`, `loki.yaml`, `tempo.yaml` | Observability stack (metrics, logs, distributed traces) | Prometheus, Loki, Tempo, Grafana | — |

### Inter-Service Communication & Database Isolation
- **Shared PostgreSQL, Isolated Schemas** (in `docker-compose.yml`): `banksimulator` uses `currentSchema=banksimulator`, `credit_scoring_service` uses `currentSchema=credit_scoring`.
- **`mortgagesurprise` → `banksimulator`**: OpenFeign clients (`BankSimulatorBlacklistClient`, `BankSimulatorSubjectClient`, `BankSimulatorTrustEventClient`) configured via `${bank.simulator.url}` (default port `8082`).
- **Shared DTO Rule**: Always modify shared request/response records and enums in `common-lib/` (never duplicate them in `mortgagesurprise/` or `banksimulator/`).

Infrastructure services in `docker-compose.yml` / `docker-compose.e2e.yml`:
- **PostgreSQL 17**, **MongoDB 7.0**, **Redis 7**, **RabbitMQ 3**, **Mailpit** (SMTP/UI test inbox).

---

## 🏛 2. Core Backend Architecture (`mortgagesurprise/`)

- **Layered Architecture** with strict separation of controllers, services, strategies, factories, repositories, and DTOs.
- **Microloan Calculation Engine**:
  - `MicroloanCalculationStrategy` (`BasicNeedsMicroloanStrategy` vs. `VanityMicroloanStrategy`).
  - `CalculationContextFactory` + `MicroloanPurposeClassifier` (semantic classification into `BASIC_NEEDS` vs. `VANITY`).
- **Financial Precision**:
  - Strictly `java.math.BigDecimal` with `RoundingMode.HALF_UP` (no `double`/`float` in financial calculations).
- **Persistence**:
  - **PostgreSQL** (Flyway migrations): users, roles, bank offers, saved scenarios, microloan config.
  - **MongoDB**: `payment_schedules`, `calculation_history`, `user_audit_logs`.
  - **Redis**: calculation caches (`calc:`, `microloan:cache:`) and rate limiting.
  - **RabbitMQ**: async rate-change recalculations and email notifications via Mailpit.
- **RBAC**:
  - Anonymous Guest: public calculators & config.
  - `ROLE_USER`: calculations, scenarios, comparison, PDF export, microloan applications.
  - `ROLE_ADMIN`: system/rate/rule configuration only; blocked (`403 Forbidden`) from user calculations and scenarios.

See [mortgagesurprise/AGENT.md](mortgagesurprise/AGENT.md) for detailed backend endpoints, schemas, and formulas.

---

## 🎨 3. Frontend & UI Testing Conventions (`frontend/` & `qa/`)

- **Stable Selectors**: Interactive controls, inputs, and result/error containers on UI pages (e.g. `frontend/src/pages/CalculatorPage.tsx`) use explicit `data-testid` attributes (such as `property-price-input`, `down-payment-input`, `calculate-button`, `calculation-result`, `calculation-error`).
  - **Rule for Agents**: When modifying or adding UI components, preserve existing `data-testid` attributes and add `data-testid` to new interactive elements instead of relying on CSS utility classes (especially since button colors can vary via A/B tests).
- **UI Test Stack** (`mortgagesurprise/src/test/kotlin/com/surprise/mortgagesurprise/qa/`):
  - **Selenide + JUnit 5 + Allure + Testcontainers (`ComposeContainer`)**.
  - UI tests extend `BaseUiTest` (tagged `@Tag("ui")`), which manages `docker-compose.e2e.yml`, cleans state via `StateCleanerUtil` before each test, and configures Selenide.
  - Page Objects live under `qa/pages/` (e.g. `MortgageCalculatorPage.kt`).
  - For controlled React `<input type="number">` fields, clear values with `Ctrl+A` + `BackSpace` before typing.

---

## 🚀 4. Build, Testing & Deployment

### Full Stack (Docker Compose)
```bash
docker compose up -d --build
```

### Backend Tests (`mortgagesurprise/`)
```powershell
cd mortgagesurprise
.\gradlew.bat test              # Unit + integration tests (excludes @Tag("ui"))
.\gradlew.bat unitTest          # Unit tests only (excludes integration & ui)
.\gradlew.bat integrationTest   # Testcontainers integration tests (@Tag("integration"))
.\gradlew.bat uiTest            # Selenide UI tests (@Tag("ui")) via docker-compose.e2e.yml
.\gradlew.bat uiTest -Dui.base.url=http://localhost:5173  # Against local Vite dev server
```

### BankSimulator Tests (`banksimulator/`)
```powershell
cd banksimulator
.\gradlew.bat test              # Unit + Testcontainers PostgreSQL integration tests
```

### Frontend Typecheck & Build (`frontend/`)
```bash
cd frontend
npm ci
npx tsc --noEmit
npm run build
```
