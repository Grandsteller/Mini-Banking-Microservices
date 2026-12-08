# Mini Banking Microservices

Spring Boot 3 microservices for a simplified bank, focusing on
distributed transactions, resilience and security.

## Architecture
(diagram: client → gateway → services, Eureka, Keycloak, Zipkin)

## Key design decisions
- Database per service; no shared tables
- Fund transfer as an orchestrated saga with compensating refunds
- Idempotency keys on debit/credit/refund to make retries safe
- Circuit breaker + retry (Resilience4j) on account-service calls
- JWT validated at the gateway AND in every service (defense in depth)
- Object-level authorization: users can only access their own accounts
- Distributed tracing with Micrometer Tracing + Zipkin

## Run it
docker compose up --build

## Demo scenarios
1. Successful transfer
2. Credit failure → automatic refund (COMPENSATED)
3. Duplicate request → single debit

## What I'd add next
Kafka events + transactional outbox, Testcontainers integration tests,
Kubernetes manifests