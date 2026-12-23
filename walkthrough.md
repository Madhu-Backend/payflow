---
description: Read when studying the PayFlow decomposition - the context map, the "break it" exercise, and interview-ready answers for the monolith-to-microservices question.
---
# PayFlow walkthrough: the story you tell in the interview

## 1. The context map

```
                         +----------------+
        caller  --->     |  api-gateway   |
                         +----------------+
                            |          |
             /api/notifications/**   everything else
                            v          v
                     +---------------+  +-------------------+
                     | notification  |  |   monolith        |
                     |   -service    |  |  (account, payment|
                     +---------------+  |   ledger, fraud)  |
                                        +-------------------+
```

Inside the monolith, the relationships between contexts:

```
  payment ---> account        (payment is downstream: it needs a balance check and a debit)
  payment ---> fraud          (downstream; fraud wraps the third party)
  payment ---> *publishes* PaymentCompleted   (upstream of ledger an
d notification)
  ledger <--- *consumes* PaymentCompleted     (downstream of payment)
  notification <--- *consumes* PaymentCompleted (downstream of payment)
```

Where the anti-corruption layer sits: **inside Fraud**. `ThirdPartyFraudApi` is the vendor's shape (account refs as strings, amounts in minor units, a raw score). `FraudService` is the translator. Nothing upstream of Fraud ever sees the vendor's model. If the vendor is replaced, only `ThirdPartyFraudApi` and its adapter change. That is the answer to "how do you stop a third-party model leaking into your core".

Payment never imports `Account` or `Fraud` classes. It depends on `AccountPort` and `FraudPort` in `contracts`. Today the app wires the in-process implementations; tomorrow the composition root (`payflow-app`) wires HTTP clients instead, and Payment does not change. That is what makes the extraction cheap.

## 2. Why not split by technical layer

A `controller-service-dao` split gives you three services that must be deployed together for every change, sharing one schema. You get all the operational cost of microservices and none of the independence. The boundaries here are drawn so each context **owns its data** and **can change on its own schedule**. That is the only split that buys you anything.

## 3. Break it on purpose

Goal: feel the coupling, so you can describe it concretely.

**The wrong way (what a rushed dev does):**

1. Open `payment/pom.xml` and add a dependency on `account`.
2. In `PaymentService`, replace `accounts.debit(...)` with a direct `AccountRepository.findById(...)` call plus a manual balance update - reading Account's table directly "just for a quick balance check".
3. Run `mvn -q test`.

Watch `ModuleBoundaryTest` go red. That red bar *is* the interview story: the boundary is enforced, so the coupling never lands.

**The runtime version (why it matters anyway):**

Now imagine there is no ArchUnit test. Rename `balance` to `availableBalance` on the `Account`entity. The monolith still compiles in places that used reflection or raw SQL, then **fails at runtime** - a balance check returns null, or a query throws "column not found". That is exactly how "a bug in the email code took down checkout": two teams sharing a deployable and a schema, so a change in one domain's data breaks another. Say this in the interview.

**Your talking point:** "We made the boundary a build failure, not a code review comment. A modular monolith only stays modular if the modules can't cheat."

## 4. Interview answers

**Q1. How did you decide service boundaries**?Event storming to find bounded contexts, then checked each candidate against four signals: language (a context owns its own ubiquitous language), team ownership (Conway's law - one team, one context), rate of change (things that change together stay together), and data ownership (a context owns its schema; nobody reads another's tables). We deliberately **rejected splitting by entity** - an "AccountService", "PaymentService", "UserService" per table is a distributed monolith. We landed on Account, Payment, Ledger, Fraud, Notification.

**Q2. When would you NOT use microservices**?Small team (under \~15 engineers), unclear domain, or no platform maturity (CI/CD, observability, on-call). Distinguishing services also means distributed transactions, eventual consistency, and a network that fails. A **modular monolith** is a valid senior answer: clean module boundaries with enforced imports give you most of the decoupling benefit at none of the operational cost, and they make a later split cheap. Merging wrongly split services is far more expensive than splitting a clean monolith later.

**Q3. How do you migrate without a big-bang release?Strangler fig.** Put the gateway in front first (no behaviour change), then route one context at a time - we started with Notification because it is lowest risk and nobody waits on it. For data, decide which context is the source of truth and which holds a copy kept current by events; during the transition use dual writes with reconciliation, then cut over per context. Feature flags let you flip routing back instantly. Each context moves independently, and the monolith shrinks until it is gone.

**Q4 (bonus). Where does the DB-per-service pain actually show**?The seamless in-process calls become network calls that can fail. `AccountPort.debit` becomes an HTTP call with timeouts and retries; a partial failure across Payment and Account needs a saga or an outbox, not a single ACID transaction. This is why you pick the lowest-risk context first - to build that muscle before it matters.

## 5. What "good" looks like at the end

- Each context: its own schema, its own deployable, no shared entity classes.
- Communication: events for notifications/ledger (async), ports for the synchronous balance check.
- The gateway is the only thing callers know.
- `ModuleBoundaryTest` still green - because you never let the boundary be crossed, even once.