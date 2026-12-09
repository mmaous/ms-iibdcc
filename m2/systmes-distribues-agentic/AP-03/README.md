# Event Sourcing + CQRS — eBank (Axon Framework)

This project follows the repository's three-module Maven layout and the bank-account workflow shown in the two supplied course/practical transcripts.

## Architecture

```text
                         Commands                         Queries
REST client ──> ebank-command-service (8077)     ebank-query-service (8078) <── REST/SSE client
                      │                                      ▲
                      │ CommandGateway                       │ QueryGateway
                      ▼                                      │
                 AccountAggregate ── events ──> Axon Server ──┘
                      │                          (gRPC 8124)
               Event Sourcing                 tracking EventHandler
               decision + evolution                  │
                                                      ▼
                                             PostgreSQL read model
                                             bank_accounts
                                             account_transactions
```

- `ebank-commons-api`: shared event payloads and `AccountStatus` enum.
- `ebank-command-service`: commands, command REST API and `AccountAggregate`.
- `ebank-query-service`: relational read model, event projections, query handlers and Server-Sent Events.
- Axon Server is the shared event store / event distribution point. PostgreSQL stores the query-side projection. This keeps the write and read models separate.

The selected upstream repository contains backend modules only; it does not contain an Angular/frontend module. This ZIP therefore includes the full backend, REST endpoints and SSE endpoint, plus an HTTP request collection for exercising the workflow.

## Requirements

- JDK 21
- Maven 3.9+
- Docker Engine with Docker Compose plugin

## 1. Configure local credentials

```bash
cp .env.example .env
```

Edit `.env` and set local development passwords. The supplied defaults are for a local learning environment only; do not reuse them outside the lab. When you change the database credentials, export the matching `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` values in the shells where you start the query service (Compose `.env` values are not automatically loaded by a Spring Boot process started on the host).

## 2. Start infrastructure

```bash
docker compose up -d postgres pgadmin axonserver
docker compose ps
```

Services:

| Service | Address | Purpose |
|---|---|---|
| PostgreSQL | `localhost:5432` | Durable query-side projection database |
| pgAdmin | http://localhost:8088 | PostgreSQL administration |
| Axon Server UI | http://localhost:8024 | Event store / Axon Server console |
| Axon Server gRPC | `localhost:8124` | Communication for both Spring Boot services |

The Compose file uses named volumes for PostgreSQL, pgAdmin and Axon Server data. `docker compose down` stops containers without deleting those volumes. **Do not use `docker compose down -v` unless you intentionally want to erase the lab data.**

## 3. Build the Maven reactor

From the repository root:

```bash
mvn clean verify
```

For a first local run, install the reactor artifacts once so each service can then be launched independently:

```bash
mvn clean install -DskipTests
```

The command/query Spring Boot modules connect to Axon Server. Start infrastructure before starting the services.

## 4. Start the command service

In terminal 1:

```bash
mvn -pl ebank-command-service spring-boot:run
```

Command API: http://localhost:8077/swagger-ui.html

## 5. Start the query service

In terminal 2:

```bash
mvn -pl ebank-query-service spring-boot:run
```

Query API: http://localhost:8078/swagger-ui.html

Both services use `AXON_SERVER_ADDRESS` and the query service also accepts `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` environment overrides.

## 6. Run the demonstration workflow

You can use `requests.http` from IntelliJ IDEA / VS Code REST Client, or use curl.

### Create an account

```bash
curl -X POST http://localhost:8077/command/accounts/create \
  -H 'Content-Type: application/json' \
  -d '{"initialBalance":10000,"currency":"MAD"}'
```

The response is the generated account ID. Copy it for the next requests.

### Activate the account

New accounts start with status `CREATED`. Credits and debits are intentionally rejected until the account is `ACTIVATED`.

```bash
curl -X PATCH http://localhost:8077/command/accounts/changeStatus \
  -H 'Content-Type: application/json' \
  -d '{"accountId":"ACCOUNT_ID","status":"ACTIVATED"}'
```

### Credit and debit

```bash
curl -X POST http://localhost:8077/command/accounts/credit \
  -H 'Content-Type: application/json' \
  -d '{"accountId":"ACCOUNT_ID","amount":500,"currency":"MAD"}'

curl -X POST http://localhost:8077/command/accounts/debit \
  -H 'Content-Type: application/json' \
  -d '{"accountId":"ACCOUNT_ID","amount":250,"currency":"MAD"}'
```

The aggregate validates positive amounts, activated status, matching currency and sufficient balance before applying events. A rejected command does not append a domain event.

### Read model and account statement

```bash
curl http://localhost:8078/query/accounts/all
curl http://localhost:8078/query/accounts/ACCOUNT_ID
curl http://localhost:8078/query/accounts/ACCOUNT_ID/statement
```

The query service consumes events using a tracking event processor and projects them into PostgreSQL. Because the query service has JPA configured, Axon can use the database-backed token store so processor progress survives service restarts. The read model is eventually consistent: a command response confirms command handling, not necessarily that the projection is already visible on the next read.

### Live account operation stream (SSE)

In a terminal:

```bash
curl -N -H 'Accept: text/event-stream' \
  http://localhost:8078/query/accounts/ACCOUNT_ID/watch
```

The subscription first emits the current statement, then pushes each new credit/debit as an `AccountTransactionView` update. Open a second terminal and submit a credit/debit command to see a live update.

### Inspect the aggregate event stream

```bash
curl http://localhost:8077/command/accounts/eventStore/ACCOUNT_ID
```

You should see the account's ordered domain events and their payloads.

## Business rules implemented

1. Initial balance must be greater than zero.
2. Credit/debit amount must be greater than zero.
3. An account must be activated before credit/debit operations.
4. Debit cannot exceed the current balance.
5. Transaction currency must match the account currency.
6. A status cannot be changed to its current value.

Account status values: `CREATED`, `ACTIVATED`, `SUSPENDED`, `BLOCKED`.

## Event replay / rebuilding the projection

Axon Server retains the event stream; PostgreSQL retains the read projection. The query-side event processor uses tracking mode. If you intentionally delete the query tables and want to rebuild them, you must also reset/recreate the `account-projection` tracking token so the processor can replay the event stream from the beginning. Do this only in a disposable lab and while the query service is stopped. Do not delete Axon Server volumes when rebuilding only the read model.

## Tests

```bash
mvn -pl ebank-command-service -am test
```

The aggregate tests cover initial account creation, credit after activation and rejection of a credit for a non-activated account. Full integration testing requires Axon Server and PostgreSQL to be running.

## Notes about the two-stage course demo

The transcript first demonstrates the Axon in-memory event store to explain command handling and event sourcing, then switches to Axon Server so independent command/query services can share the event log. This repository is the distributed, three-module version, so the runnable setup in this ZIP uses Axon Server by default. A process-local in-memory store is not a substitute for Axon Server when the command and query sides run as two separate applications.
