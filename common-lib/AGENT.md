# 🤖 AGENT.md — Shared Contracts Specification (`common-lib`)

> `common-lib` (`com.surprise:common-lib`, Java 25 `java-library`) holds the shared DTOs and enums used across `mortgagesurprise/`, `banksimulator/`, and `credit_scoring_service/`.

---

## 📦 1. Packages & Contracts

### `com.surprise.common.dto.simulator.*` (used by `mortgagesurprise` ↔ `banksimulator`)
- **Requests / Responses:** `BlacklistCheckRequest`, `BlacklistCheckResponse`, `CreateSubjectRequest`, `SubjectResponse`, `RegisterEventRequest`, `TrustEventResponse`, `DocumentDto`.
- **Enums:**
  - `RiskLevel`: `LOW`, `MEDIUM`, `HIGH`
  - `DocumentType`: document types attached to subjects (e.g., `PASSPORT`)
  - `TrustEventType`: `PAYMENT_ON_TIME`, `PAYMENT_DELAY`, `OVERDUE_30_DAYS`, `OVERDUE_60_DAYS`, `OVERDUE_90_DAYS`, `LOAN_CLOSED`, `HARD_BLOCK_MANUAL`, `HARD_UNBLOCK_MANUAL`, `FRAUD_SUSPECTED`, `BANKRUPTCY`

### `com.surprise.common.dto.scoring.*` (used by `mortgagesurprise` ↔ `credit_scoring_service`)
- **Requests / Responses:** `LoanApplicationRequest`, `CreditDecisionResponse`, `AgeRuleDto`, `AgeRuleRequest`, `CityRuleDto`, `CityRuleRequest`, `CountryRuleDto`, `CountryRuleRequest`, `GenderRuleDto`, `GenderRuleRequest`.
- **Enums:** `RuleType`.

---

## 📏 2. Rules for Agents

1. **Single Source of Truth:** Never duplicate shared DTOs inside `mortgagesurprise/` or `banksimulator/`. Always modify contracts here.
2. **Backward Compatibility:** Changing field names, types, or enum constants in `common-lib` affects both producers and consumers—always verify all consumers after editing.
3. **Pure Contracts:** Keep `common-lib` free of Spring Web/JPA/Mongo dependencies (only `jakarta.validation-api` and `lombok` are included).
