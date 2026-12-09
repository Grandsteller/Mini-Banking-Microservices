# Mini Banking Microservices

Spring Boot 4 / Spring Cloud microservices for a simplified bank,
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

```
Browser / requests.http
        │  JWT (Bearer)
        ▼
   ┌─────────┐
   │ Gateway │  :8080  — validates JWT, routes via Eureka (lb://)
   └────┬────┘
        │
   ┌────┴──────────────────────────┐
   │                               │
   ▼                               ▼
account-service :8083    transaction-service :8082
   (JPA + MySQL)              (saga orchestrator)
                                   │  Feign + idempotency key
                                   ▼
                           account-service :8083

Supporting infrastructure
  Eureka      :8761   service discovery
  Keycloak    :8180   OAuth2 / JWT issuer
  Zipkin      :9411   distributed tracing
  MySQL       :3306   shared DB host, separate schemas per service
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

## What to add next

- Kafka events + transactional outbox (guarantee exactly-once delivery)
- Testcontainers integration tests for the full saga
- Kubernetes manifests / Helm chart