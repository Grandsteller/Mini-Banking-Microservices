# Mini Banking Microservices

Spring Boot **4.2** / Spring Cloud **2026.0** microservices for a simplified bank,
demonstrating distributed saga transactions, resilience, and security.

---

## Repository layout

```
.
├── Eureka-Server/        Service registry (Spring Cloud Netflix Eureka)
├── Gateway/              API Gateway (Spring Cloud Gateway + JWT validation)
├── account-service/      Accounts, debit/credit/refund, idempotency keys
├── customer-service/     Customer profiles (stub — ready to extend)
├── transaction-service/  Transfer saga orchestrator (Resilience4j CB + retry)
├── keycloak/
│   └── bank-realm.json   Auto-imported Keycloak realm (client + demo user)
├── docker-compose.yml
├── .env.example
└── requests.http         Runnable demo (IntelliJ HTTP Client / VS Code REST)
```

---

## Architecture

```mermaid
graph TD
    Client["Browser / requests.http<br/>(JWT Bearer)"]

    subgraph infra["Infrastructure"]
        KC["Keycloak :8180<br/>OAuth2 / JWT issuer"]
        EU["Eureka :8761<br/>Service discovery"]
        ZK["Zipkin :9411<br/>Distributed tracing"]
        MY["MySQL :3306<br/>account_db · customer_db · transaction_db<br/>(separate users per schema)"]
    end

    GW["Gateway :8080<br/>JWT validation<br/>lb:// routing via Eureka"]
    AS["account-service :8083<br/>Accounts · debit/credit/refund<br/>Idempotency keys"]
    TS["transaction-service :8082<br/>Saga orchestrator<br/>Resilience4j CB + retry<br/>Recovery job"]
    CS["customer-service :8081<br/>Customer profiles"]

    Client -->|JWT| GW
    GW -->|route lb://account-service| AS
    GW -->|route lb://transaction-service| TS
    GW -->|route lb://customer-service| CS
    TS -->|"Feign + idempotency key<br/>(fixed URL, not Eureka)"| AS
    AS & TS & CS --> MY
    AS & TS & GW --> ZK
    AS & TS & CS & GW --> EU
    GW -->|"JWK URI"| KC
    AS -->|"JWK URI"| KC
    TS -->|"JWK URI + client_credentials"| KC
```

---

## Key design decisions

| Concern | Decision |
|---|---|
| Distributed transaction | Orchestrated saga in `TransferOrchestrator` |
| Compensation | Credit failure triggers `refund()` on the sender account |
| Idempotency | Every debit/credit/refund carries an `Idempotency-Key` header; duplicates are no-ops |
| Resilience | Resilience4j circuit breaker + exponential-backoff retry on account-service calls |
| Security | JWT validated at Gateway AND in each service (defense in depth); object-level `@PreAuthorize` on GET account |
| Tracing | Micrometer Tracing → Zipkin |
| Config | No secrets in Git; `${ENV_VAR:default}` in every `application.properties` |

---

## One-command startup

```bash
# 1. Copy and (optionally) edit secrets
cp .env.example .env

# 2. Build images and start everything
docker compose up --build
```

> **Fresh volume required.**
> `mysql/init.sql` runs only once, on an empty data volume.
> If you have an existing `mysql-data` volume from the old single-database setup, drop it first:
> ```bash
> docker compose down -v
> docker compose up --build
> ```

Startup order enforced by Docker health checks:
`mysql → keycloak → eureka-server → account-service → transaction-service → gateway`

Allow ~2 minutes for Keycloak to import the realm and all services to register.

---

## Demo scenarios (see `requests.http`)

Open `requests.http` in IntelliJ IDEA or VS Code (REST Client extension).

### Step 0 — Get a token
```
POST http://localhost:8180/realms/bank/protocol/openid-connect/token
grant_type=client_credentials&client_id=banking-app&client_secret=banking-app-secret
```

### Step 1 — Happy path transfer (→ COMPLETED)
Transfer $100 from account 1 (ACC-001, $10 000) to account 2 (ACC-002, $5 000).

```json
POST /api/transactions/transfer
{ "fromAccount": 1, "toAccount": 2, "amount": 100.00, "idempotencyKey": "txn-happy-001" }
```
Expected: `"status": "COMPLETED"` — ACC-001 balance drops to $9 900.

### Step 2 — Failure path (→ COMPENSATED)
Credit to non-existent account 9999 fails; orchestrator automatically refunds ACC-001.

```json
{ "fromAccount": 1, "toAccount": 9999, "amount": 50.00, "idempotencyKey": "txn-fail-001" }
```
Expected: `"status": "COMPENSATED"` — ACC-001 balance unchanged.

### Step 3 — Duplicate idempotency key (→ single debit)
Resend Step 1 with the same `idempotencyKey`. Account-service finds the existing
key and returns the cached result without touching balances again.

Expected: `"status": "COMPLETED"` — ACC-001 balance still $9 900, not $9 800.

---

## Running tests

```bash
# Unit test: TransferOrchestrator compensation logic (pure Mockito, no DB)
cd transaction-service && ./gradlew test

# DataJpaTest: duplicate idempotency key → single debit (H2 in-memory)
cd account-service && ./gradlew test
```

---

## Seed data

`account-service/src/main/resources/data.sql` inserts two accounts on first
startup (idempotent — `ON DUPLICATE KEY UPDATE` is a no-op on restart):

| ID | Account No | Balance | Owner |
|----|-----------|---------|-------|
| 1  | ACC-001   | $10 000 | alice |
| 2  | ACC-002   | $5 000  | alice |

---

## Known limitations

| Limitation | Detail |
|---|---|
| No transactional outbox | Transfer status is written to the DB and the Feign call is made separately — not atomic. A crash between save and call leaves a `DEBITED` transfer; the recovery job picks it up within ~2 minutes. |
| `UNKNOWN` requires manual reconciliation | The saga cannot safely retry in either direction without knowing whether the previous step applied. These are logged as warnings and need ops review. |
| Recovery job is single-instance only | Running multiple `transaction-service` replicas causes duplicate recovery attempts on the same transfer. Needs `SELECT FOR UPDATE` or a distributed lock before scaling out. |
| Shared MySQL host | Separate schemas enforce logical isolation but not physical fault isolation. A production system would use separate DB instances so one schema's load cannot starve the others. |
| No dead-letter escalation | After repeated recovery failures, `COMPENSATION_FAILED` transfers are only logged — there is no automatic alert or escalation to an ops queue. |

---

## What to add next

- Kafka events + transactional outbox (at-least-once delivery + idempotent consumers)
- Testcontainers integration tests for the full saga
- Kubernetes manifests / Helm chart