# PayFlow

A runnable playground for the exact scenario in your notes: a Spring Boot monolith being carved
into microservices, one bounded context at a time, with a guardrail that keeps the boundaries honest.

Stack: Java 21, Spring Boot 3.3, Spring Cloud Gateway, H2 in-memory. Maven multi-module.

## The contexts and where they live

| Bounded context | Module | DB schema | Notes |
|---|---|---|---|
| Account | `account` | `account` | Source of truth for balances. |
| Payment | `payment` | `payment` | Orchestrates a payment. |
| Ledger | `ledger` | `ledger` | Reacts to `PaymentCompleted`. |
| Fraud | `fraud` | `fraud` | Wraps a third-party scorer behind an anti-corruption layer. |
| Notification | `notification` | `notification` | Lowest risk. The first one extracted. |
| (shared) | `contracts` | - | The only thing modules may share: ports + events. |

Two wiring rules the build enforces:

1. A context may only depend on other contexts through `contracts` (ports and events).
2. No context may reach into another context's entity or repository package.

Both are checked by `payflow-app/src/test/java/com/payflow/app/ModuleBoundaryTest.java` (ArchUnit).

## How the call works today

```
POST /api/payments
   -> PaymentService
        -> FraudPort.check(...)      (in-process call today, HTTP tomorrow)
        -> AccountPort.debit(...)    (in-process call today, HTTP tomorrow)
        -> save Payment
        -> publish PaymentCompleted  (in-process event today, broker message tomorrow)
             -> LedgerListener
             -> NotificationListener
```

The two `->` into Fraud and Account, and the `publish`, are the three seams you will turn into
network hops when you split.

## Run it

```bash
# 1. build everything and run the boundary + smoke tests
mvn -q test

# 2. monolith (port 8080)
mvn -q -pl payflow-app -am spring-boot:run

# 3. the extracted service (port 8082) - start in a second terminal
mvn -q -pl notification-service -am spring-boot:run

# 4. the gateway (port 8081) - start in a third terminal
mvn -q -pl api-gateway -am spring-boot:run
```

## Try the happy path

```bash
# create an account with 500.00
curl -s localhost:8081/api/accounts -H 'Content-Type: application/json' \
  -d '{"ownerName":"Ada","ownerEmail":"ada@example.com","balance":500.00,"currency":"GBP"}'

# pay 120.00 from it (paste the account id from above)
curl -s localhost:8081/api/payments -H 'Content-Type: application/json' \
  -d '{"accountId":"<ID>","amount":120.00,"currency":"GBP","ownerEmail":"ada@example.com"}'

# list the notifications that the event produced
curl -s localhost:8081/api/notifications
```

Route `/api/notifications` through the gateway before and after the cutover (see
`api-gateway/src/main/resources/application.yml`) and the response comes from the monolith first,
then the standalone service. That is the strangler fig, in one YAML block.

## Your checklist, mapped to files

- [ ] **Context map** -> `walkthrough.md` (upstream/downstream + where the ACL sits).
- [ ] **Own schema, no cross-module entity imports** -> each module ships `db/schema/<name>.sql`,
      and `ModuleBoundaryTest` fails the build on a cross-context import.
- [ ] **Route `/api/notifications/**` to the new service** -> `api-gateway/.../application.yml`.
- [ ] **Break it on purpose** -> `walkthrough.md`, "Break it" section.

Then read `walkthrough.md` for the interview answers.
