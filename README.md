# Boarding House Management System (BHMS)

Web app for one landlord managing multiple boarding-house buildings. Full conventions, domain rules and roadmap: see [AGENTS.md](AGENTS.md).

## Structure

| Path | Purpose |
|---|---|
| `pom.xml` | Maven parent POM (Spring Boot 3.5.15, Spring Cloud 2025.0.3, Java 21) |
| `services/common-lib` | Pure Java contracts (envelope, error codes, events) |
| `services/common-web` | Servlet infrastructure shared by business services |
| `services/api-gateway` | Spring Cloud Gateway (reactive), port 8080 |
| `services/{identity,property,rental,billing,notification}-service` | Business services, ports 8081-8085 |
| `frontend/` | Next.js app, port 3000 |
| `infra/` | Docker Compose, `.env.example`, Postgres init script |

## Run

```bash
cp infra/.env.example infra/.env   # then replace every "change-me"
cd infra
docker compose up --build
```

`docker-compose.override.yml` (merged automatically) publishes service ports 8081-8085 for Swagger. Do not use it in production: `docker compose -f docker-compose.yml up`.

| Component | URL |
|---|---|
| Frontend | http://localhost:3000 |
| Gateway | http://localhost:8080 |
| RabbitMQ UI | http://localhost:15672 |
| Mailpit UI | http://localhost:8025 |

Smoke checks once the stack is up:

```bash
curl -s localhost:8080/actuator/health          # {"status":"UP"}
curl -si localhost:8080/api/v1/rooms | head -1  # 401 with the error envelope (no token)
```

## Develop

```bash
mvn -B verify                                   # backend (from repo root)
cd frontend && pnpm install
pnpm dev | lint | typecheck | build             # frontend
```

## Local configuration

Running a service from the IDE uses `localhost` defaults. The gateway refuses to start without `JWT_SECRET` (>= 32 bytes), and `/internal/**` rejects every call while `INTERNAL_API_KEY` is empty, so export both:

```bash
export JWT_SECRET=local-dev-secret-at-least-32-bytes-long
export INTERNAL_API_KEY=local-dev-key
```

Frontend (`frontend/.env.local`, git-ignored): `NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1`, `GATEWAY_URL=http://localhost:8080`.

## Lab 02: database and CRUD for property-service and rental-service

Each service owns one PostgreSQL database (`property_db`, `rental_db`), created by `infra/postgres/init-databases.sql` and migrated by Flyway (`src/main/resources/db/migration`). Hibernate only validates the schema (`ddl-auto=validate`).

| Service | Tables | CRUD endpoints (`/api/v1`, ADMIN) |
|---|---|---|
| property-service (8082) | properties, rooms, amenities, room_amenities | `/properties`, `/properties/{id}/rooms`, `/rooms/{id}`, `/rooms/{id}/status`, `/amenities` |
| rental-service (8083) | tenants, contracts | `/tenants`, `/contracts` (DRAFT only), `/contracts/rooms/{roomId}/availability` |

Creating a contract calls `GET /internal/rooms/{id}` on property-service (OpenFeign, `X-Internal-Api-Key`) to check the room is AVAILABLE and to snapshot its code and property.

### Run

```bash
cd infra && cp .env.example .env     # set POSTGRES_PASSWORD
docker compose up -d postgres        # publishes 5432
export POSTGRES_USER=bhms POSTGRES_PASSWORD=<same as .env> INTERNAL_API_KEY=local-dev-key
mvn -pl services/property-service spring-boot:run     # terminal 1
mvn -pl services/rental-service spring-boot:run       # terminal 2
```

Tests start their own PostgreSQL with Testcontainers, so Docker must be running: `mvn -B verify`.

### Try it (curl or Postman)

Call the services directly with the headers the gateway would inject. Responses use the `{success, data}` envelope; copy the `id`s from them.

```bash
H='-H X-User-Id:11111111-1111-1111-1111-111111111111 -H X-User-Roles:ADMIN -H Content-Type:application/json'
# 1. property-service
curl -s $H -X POST localhost:8082/api/v1/properties -d '{"code":"NT01","name":"Nha tro Hoa Mai","address":"12 Nguyen Van Cu, Can Tho","electricityUnitPrice":3500,"waterUnitPrice":15000}'
curl -s $H -X POST localhost:8082/api/v1/properties/<propertyId>/rooms -d '{"code":"P101","floor":1,"basePrice":1800000,"maxOccupants":2}'
curl -s $H "localhost:8082/api/v1/properties/<propertyId>/rooms?status=AVAILABLE"
# 2. rental-service
curl -s $H -X POST localhost:8083/api/v1/tenants -d '{"fullName":"Nguyen Van A","phone":"0901234567","idNumber":"012345678901"}'
curl -s $H localhost:8083/api/v1/contracts/rooms/<roomId>/availability
curl -s $H -X POST localhost:8083/api/v1/contracts -d '{"roomId":"<roomId>","primaryTenantId":"<tenantId>","startDate":"2026-04-01","endDate":"2027-03-31","monthlyRent":1800000,"depositAmount":1800000,"initialElectricIndex":100,"initialWaterIndex":20}'
```

Expected checks: duplicate code or ID number returns 409, invalid body returns 400 with field details, an overlapping period returns 409 `CONTRACT_OVERLAP`, and stopping property-service makes contract creation return 503 `DOWNSTREAM_UNAVAILABLE`. Deletes are soft: the row stays with `deleted_at` set.

The `/admin/properties` page needs a login, which arrives with the identity phase.

## Lab 03: activate and terminate contracts across services

Load the optional sample data (after both services ran once so Flyway created the tables):

```bash
psql -U "$POSTGRES_USER" -d property_db -f database/property_db_sample.sql
psql -U "$POSTGRES_USER" -d rental_db -f database/rental_db_sample.sql
```

Business flow (rental-service coordinates, property-service owns room status):

```bash
# DRAFT -> ACTIVE: room AVAILABLE -> OCCUPIED in property-service first
curl -X POST http://localhost:8083/api/v1/contracts/<contractId>/activate
# ACTIVE -> TERMINATED: room OCCUPIED -> AVAILABLE
curl -X POST http://localhost:8083/api/v1/contracts/<contractId>/terminate
```

Error mapping: unknown room 404 `ROOM_NOT_FOUND`, room not free 409 `ROOM_NOT_AVAILABLE`, wrong contract state 409 `CONTRACT_INVALID_STATE`, property-service down or timing out 503 `DOWNSTREAM_UNAVAILABLE`, other property-service failures 502 `DOWNSTREAM_ERROR`. If the second step of a flow fails, the first one is rolled back (compensation), since no remote call runs inside a DB transaction.

The `/admin/contracts` page offers create, activate and terminate, and needs a login like the other admin pages.

## Lab 04: asynchronous messaging with RabbitMQ

Business flow: when an admin activates or terminates a contract, **rental-service** (producer) publishes an event; **billing-service** (consumer) reacts without rental waiting for it.

| Item | Value |
|---|---|
| Exchange | `bhms.events` (topic, durable) |
| Routing keys | `contract.activated`, `contract.terminated` |
| Queues | `billing.contract-activated`, `billing.contract-terminated` (each with `<queue>.dlq` via `bhms.events.dlx`) |
| Message | `EventEnvelope<ContractEventPayload>` as JSON (record DTOs in `common-lib`) |
| Result | activated: deposit invoice `DEP-<contractNo>` (status ISSUED); terminated: unpaid deposit invoice becomes CANCELLED |

Rules implemented: the event is published only after the contract change is committed; the consumer is idempotent (`processed_events` + unique `(contract_id, type)`); invalid data (missing fields, negative deposit, unreadable JSON) is rejected without requeue and ends in the DLQ; other errors are retried 3 times, then dead-lettered. RabbitMQ is the broker from `infra/docker-compose.yml` (UI at http://localhost:15672, credentials from `infra/.env`).

Run (RabbitMQ and both services up, sample data loaded):

```bash
curl -X POST http://localhost:8083/api/v1/contracts/<draftContractId>/activate
curl http://localhost:8084/api/v1/invoices          # deposit invoice appears
curl -X POST http://localhost:8083/api/v1/contracts/<id>/terminate
```

Test cases from the handout:
1. Consumer running: the invoice is created within a moment.
2. Consumer stopped: start billing-service with `BILLING_LISTENER_AUTO_STARTUP=false`, activate a contract, then check `billing.contract-activated` in the RabbitMQ UI: Ready = 1.
3. Consumer back: restart billing-service normally; Ready drops to 0 and the invoice appears.
4. Many requests: activate several contracts quickly and watch Ready/Unacked (prefetch = 1).
5. Invalid data: in the RabbitMQ UI publish a message with a negative `depositAmount` (or non-JSON body) to `bhms.events` with routing key `contract.activated`; it lands in `billing.contract-activated.dlq`.

Not done on purpose: the `@Async` / `AsyncDemoController` demo (a teaching exercise that does not belong in the real services), and an outbox table (if RabbitMQ is down at publish time the event is logged and lost).
