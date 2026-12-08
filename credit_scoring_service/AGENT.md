# System Overview & Objectives

---

The microservice is designed to:

- Ingest real-time expense transactions in foreign and local currencies (KZT, RUB, etc.) and save them to its dedicated database.
- Convert transaction amounts into USD using daily close rates (close or previous_close).
- Track and manage monthly expense limits in USD separately for two categories: product and service (default: 1000.00 USD if no limit is explicitly set).
- Mark transactions exceeding the available monthly limit with a technical flag (limit_exceeded = true) in real time, handling concurrency safely via pessimistic database locks.
- Provide a client-facing API to set new limits, list existing limits, and fetch all transactions that exceeded their limits.
- Expose Model Context Protocol (MCP) servers (PostgreSQL Read-Only and Spring AI Client API) for AI Agent integration.

---

AI Agent Commands & Runbook
AI agents working in this repository MUST use the following explicit terminal commands for building, testing, and managing local environment components:

1. Compilation & Verification
   Compile project:
   ```bash
    .\mvnw.cmd compile -DskipTests
    ```
   Run full test suite (JUnit 5 + Testcontainers):
    ```bash
   .\mvnw.cmd test
   ```
   Run a single test class:
    ```bash
    .\mvnw.cmd test -Dtest=TransactionExecutionServiceTest
   ```
2. Infrastructure & Docker Compose
   Start PostgreSQL and Redis services:
    ```bash
    docker compose up -d postgres redis
    ```
   Start full application stack via Docker:
    ```bash
    docker compose up -d
    ```
   Stop local containers:
    ```bash
   docker compose down
    ```
3. Running the Spring Boot Application
   Run application locally:
   .\mvnw.cmd spring-boot:run
