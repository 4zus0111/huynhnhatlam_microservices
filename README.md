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

## Demo: rental-service calls property-service (Lab 01 style)

property-service (8082) serves sample properties/rooms from memory; rental-service (8083) asks it for a room's status through `GET /internal/rooms/{id}` (OpenFeign, `X-Internal-Api-Key`).

```bash
export INTERNAL_API_KEY=local-dev-key
mvn -pl services/property-service spring-boot:run     # terminal 1
mvn -pl services/rental-service spring-boot:run       # terminal 2
```

Call the services directly with the identity headers the gateway would inject:

```bash
H='-H X-User-Id:11111111-1111-1111-1111-111111111111 -H X-User-Roles:ADMIN'
curl -s $H localhost:8082/api/v1/properties
curl -s $H localhost:8082/api/v1/properties/11111111-1111-1111-1111-111111111111/rooms
# rental -> property (expect "available": true for P101, false for P102)
curl -s $H localhost:8083/api/v1/contracts/rooms/aaaaaaa1-0000-0000-0000-000000000101/availability
curl -s $H localhost:8083/api/v1/contracts/rooms/aaaaaaa1-0000-0000-0000-000000000102/availability
```

Stop property-service and repeat the last call: expect HTTP 503 `DOWNSTREAM_UNAVAILABLE`. An unknown room id returns 404 `ROOM_NOT_FOUND`. The `/admin/properties` page shows the same data but needs a login, which arrives with the identity phase.
