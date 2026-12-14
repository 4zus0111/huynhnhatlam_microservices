# AGENTS.md — Boarding House Management System (BHMS)

> This file is the **single source of truth** for any AI Agent working on this repository.
> Read it fully before writing code. If a request conflicts with this file, **ask the human first** (see §15).
> Project name `BHMS` and base package `com.bhms` are placeholders; rename in one pass if the team chooses another name.

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [Locked Technical Decisions](#2-locked-technical-decisions)
3. [Repository Structure](#3-repository-structure)
4. [Architecture & Service Catalog](#4-architecture--service-catalog)
5. [Cross-Cutting Backend Standards](#5-cross-cutting-backend-standards)
6. [Authentication & Authorization](#6-authentication--authorization)
7. [Domain Model & Business Rules](#7-domain-model--business-rules)
8. [API Inventory](#8-api-inventory)
9. [Event Catalog (RabbitMQ)](#9-event-catalog-rabbitmq)
10. [Media Handling (Cloudinary)](#10-media-handling-cloudinary)
11. [Frontend Standards](#11-frontend-standards)
12. [Infrastructure, Configuration & CI](#12-infrastructure-configuration--ci)
13. [Testing Strategy](#13-testing-strategy)
14. [Roadmap & Definition of Done](#14-roadmap--definition-of-done)
15. [Agent Working Rules](#15-agent-working-rules)

---

## 1. Project Overview

A web application for **one landlord** who manages **multiple boarding-house buildings (properties)**, each with many rooms. Tenants log in to view their contract, invoices, report incidents, and receive notifications.

### 1.1 Roles

| Role     | Description                                   |
|----------|-----------------------------------------------|
| `ADMIN`  | The landlord. Full access to all data.        |
| `TENANT` | A renter. Access only to **their own** data.  |

No public/guest pages except login, forgot/reset password. No multi-tenancy (SaaS) — do **not** add `ownerId` scoping.

### 1.2 In-scope features (MVP)

1. Property & room management (status, price, amenities, images).
2. Tenant profiles (personal info, national ID/CCCD, emergency contact).
3. Rental contracts (deposit, renewal, termination, co-occupants, PDF export).
4. Monthly electricity/water meter readings (with optional photo).
5. Monthly invoices + payment tracking + outstanding debt, VietQR on invoices.
6. Incident / repair requests (with photos, status workflow, comments).
7. Notifications (email + in-app).
8. Dashboard (revenue, occupancy rate, outstanding debt, open incidents).

### 1.3 Advanced features (included)

- Scheduler: auto-generate monthly invoices, payment reminders, contract-expiry reminders.
- Soft delete + auditing (`createdAt`, `updatedAt`, `createdBy`, `updatedBy`).
- Fully responsive UI (mobile-first for tenant pages).
- PDF export (invoice, contract) and Excel export (revenue/debt reports).
- Optional Google sign-in (§6.4).

### 1.4 Explicitly out of scope (do NOT build unless the human asks)

Public room listing / booking, multi-owner SaaS, staff role, expense tracking, announcements/house rules, vehicle/temporary-residence registration, online payment gateways (PayOS/VNPay), chatbot, OCR, Excel import, i18n beyond Vietnamese, Redis, Kafka, Kubernetes, Keycloak, Eureka, Spring Cloud Config, distributed tracing stacks (Zipkin/ELK/Loki).

### 1.5 Language policy

- **Code, comments, commit messages, API field names, error codes, docs: English.**
- **UI text shown to end users: Vietnamese only** (hard-coded in a central `messages` module on FE; no i18n library).
- Backend `message` fields in error responses: English (FE maps `error.code` → Vietnamese message).

---

## 2. Locked Technical Decisions

| Area | Decision |
|---|---|
| Language / runtime | Java 21 (LTS), Spring Boot 3.5.x (latest 3.x), Spring Cloud 2025.0.x (verify the Boot ↔ Cloud compatibility matrix before upgrading) |
| Build | Maven multi-module (parent POM at repo root) |
| Repo layout | Monorepo |
| Backend libs | Spring Web, Spring Data JPA, Bean Validation, Spring Security, Spring AMQP, Spring Mail + Thymeleaf (email templates), Lombok, MapStruct, Springdoc OpenAPI, Actuator, OpenFeign **or** `RestClient` (see §5.7), Resilience4j, Flyway, jjwt, OpenPDF, Apache POI, Cloudinary Java SDK, google-api-client (ID token verification) |
| Gateway | Spring Cloud Gateway (reactive) |
| Service discovery / config | **None.** Static routes using Docker Compose DNS names; config via `application.yml` + environment variables |
| Messaging | RabbitMQ (topic exchange) for domain events; REST (sync) for queries/commands that need an immediate answer |
| Database | PostgreSQL 16, **one container**, **one database per service**, no cross-database joins/FKs; Flyway migrations |
| Architecture per service | Layered (`controller → service → repository`), **package-by-feature** |
| Auth | JWT access token (15 min) + rotating refresh token (DB-stored, hashed) + optional Google sign-in |
| Frontend | Next.js (latest stable, App Router, TypeScript, Tailwind), shadcn/ui, React Hook Form + Zod, TanStack Query, Zustand, TanStack Table, Recharts (shadcn charts), Axios, date-fns, sonner, `openapi-typescript`; pnpm |
| Storage | Cloudinary, **signed direct upload** from browser; private assets for ID documents |
| Payments | Manual confirmation by admin; VietQR image via `https://img.vietqr.io` (free, no key) |
| Email | Spring Mail. Dev: Mailpit/MailHog container. Prod: Gmail SMTP or Brevo free tier |
| Deployment | Dockerfile per service + `docker-compose.yml` for the whole stack + GitHub Actions CI |
| Observability | Actuator health/info endpoints + structured logs with `traceId` (generated at gateway, propagated via `X-Request-Id`) |

---

## 3. Repository Structure

```
bhms/
├── AGENTS.md
├── README.md                       # how to run, ports, env vars, screenshots
├── pom.xml                         # parent POM (packaging=pom, dependencyManagement, plugin mgmt)
├── services/
│   ├── common-lib/                 # PURE JAVA: ApiResponse, PageResponse, ErrorCode, header constants, event envelope + payload records
│   ├── common-web/                 # SERVLET starter: global exception handler, gateway-header auth filter,
│   │                               #   internal-API-key filter, JPA auditing, request-id/MDC filter, Feign interceptor
│   ├── api-gateway/                # port 8080
│   ├── identity-service/           # port 8081
│   ├── property-service/           # port 8082
│   ├── rental-service/             # port 8083
│   ├── billing-service/            # port 8084
│   └── notification-service/       # port 8085
├── frontend/                       # Next.js app, port 3000
├── infra/
│   ├── docker-compose.yml
│   ├── docker-compose.override.yml # DEV ONLY: publishes service ports for Swagger/debug
│   ├── .env.example                # committed; real `.env` is git-ignored
│   └── postgres/init-databases.sql # creates identity_db, property_db, rental_db, billing_db, notification_db
├── docs/                           # optional: diagrams, ADRs
└── .github/workflows/ci.yml
```

### 3.1 `common-lib` / `common-web` rules

- Contain **only** cross-cutting infrastructure and **contracts** (DTOs/events). **No business logic, no entities, no repositories.**
- `api-gateway` (reactive) may depend on `common-lib` **only**, never on `common-web`.
- Changing an event payload in `common-lib` is a contract change → ask first (§15).

### 3.2 Standard service layout (package-by-feature)

```
services/property-service/src/main/java/com/bhms/property/
├── PropertyServiceApplication.java
├── config/                  # OpenAPI, Feign/RestClient, Rabbit, Security config
├── property/                # feature package
│   ├── PropertyController.java
│   ├── PropertyService.java        (interface optional; class is fine)
│   ├── PropertyRepository.java
│   ├── Property.java               (entity)
│   ├── PropertyMapper.java         (MapStruct)
│   └── dto/                        (CreatePropertyRequest, UpdatePropertyRequest, PropertyResponse, ...)
├── room/ ...
├── amenity/ ...
├── internal/                # controllers under /internal/** (service-to-service only)
└── exception/               # service-specific ErrorCode enum + exceptions
src/main/resources/
├── application.yml          # + application-docker.yml
└── db/migration/V1__init.sql, V2__...sql
```

Naming: `XxxController`, `XxxService`, `XxxRepository`, `XxxMapper`, `CreateXxxRequest`, `UpdateXxxRequest`, `XxxResponse`, `XxxEvent`.

---

## 4. Architecture & Service Catalog

```
Browser ──► Next.js (3000) ──► API Gateway (8080) ──► identity / property / rental / billing / notification
                 │  (Route Handlers hold refresh cookie)        │
                 └──► Cloudinary (direct signed upload)         └──► RabbitMQ ──► notification-service ──► SMTP
                                                                PostgreSQL (1 container, 5 databases)
```

| Service | DB | Responsibilities |
|---|---|---|
| `api-gateway` | — | Static routing for `/api/v1/**`, CORS, JWT verification, strips spoofed `X-User-*` headers and injects trusted ones, generates `X-Request-Id`. **Does not route `/internal/**`.** |
| `identity-service` | `identity_db` | Users, roles, login, Google sign-in, refresh tokens, password reset, **media signature endpoints** (platform concern; see §10) |
| `property-service` | `property_db` | Properties, rooms, amenities, room images, property services (internet, trash, parking…), per-property unit prices and bank account for VietQR |
| `rental-service` | `rental_db` | Tenant profiles, contracts, co-occupants, renewals, contract PDF, incidents + comments |
| `billing-service` | `billing_db` | Meter readings, invoices (+ items), payments, VietQR URL, invoice PDF, reports + Excel export, **schedulers** |
| `notification-service` | `notification_db` | Consumes events, sends emails (Thymeleaf templates), stores in-app notifications, email log |

### 4.1 Data ownership & cross-service references

- Each service **owns** its tables. Other services reference rows **only by UUID** (no FK across databases).
- Services that need display data **snapshot it** at creation time (e.g., an invoice stores `roomCode`, `propertyName`, `tenantName`, `tenantEmail`, `tenantUserId`). Do not call other services at read time just to render lists.
- All primary keys: `UUID` (application-generated, `@UuidGenerator`).

### 4.2 Synchronous calls (REST, via `/internal/**`)

| Caller | Callee | Purpose |
|---|---|---|
| rental → property | `GET /internal/rooms/{id}`, `PATCH /internal/rooms/{id}/status` | Validate room availability on contract creation; set `OCCUPIED` on activation, `AVAILABLE` on termination |
| rental → identity | `POST /internal/users` | Create a tenant login account |
| billing → rental | `GET /internal/contracts/active`, `GET /internal/contracts/{id}` | Active contracts, initial meter indexes, contract snapshot for invoices |
| billing → property | `GET /internal/rooms/{id}/pricing` | Unit prices, active room services, bank account info (snapshot into invoice) |
| notification → identity | `GET /internal/users?role=ADMIN` | Resolve admin recipients for admin-targeted events |

Rules: wrap every outbound call with Resilience4j (`@Retry` max 3, `@CircuitBreaker`, timeouts 3s connect / 5s read). Map downstream failures to `DOWNSTREAM_UNAVAILABLE` (HTTP 503). **Never** call a service synchronously from inside a DB transaction that holds locks for long; call first, then persist.

### 4.3 Asynchronous communication

RabbitMQ events are used for **notifications and fan-out only**, never for data the caller needs immediately. See §9.

### 4.4 Dashboard aggregation

No backend aggregation service. The frontend composes the dashboard by calling several endpoints in parallel with TanStack Query (revenue/debt from billing, occupancy from property, incident counts from rental).

---

## 5. Cross-Cutting Backend Standards

### 5.1 API conventions

- Prefix **`/api/v1`** for public APIs; **`/internal`** for service-to-service (not exposed by gateway).
- JSON, `camelCase` fields, ISO-8601 dates (`2026-03-01`, `2026-03-01T10:15:30Z`), enums as `UPPER_SNAKE_CASE` strings.
- Money: `BigDecimal`, VND, stored as `NUMERIC(15,0)`; round `HALF_UP` per invoice line. Never use `double`/`float` for money.
- Time: store `timestamptz` (`Instant`), business logic (schedulers, billing periods) uses zone `Asia/Ho_Chi_Minh`. Billing period is a string `YYYY-MM`.
- Use HTTP verbs/status properly: `201` + `Location` on create, `204` on delete, `400` validation, `401` unauthenticated, `403` forbidden, `404` not found, `409` conflict/business-rule violation, `422` is **not** used, `503` downstream down.

### 5.2 Response envelope (all public endpoints)

Success:
```json
{ "success": true, "data": { }, "error": null, "traceId": "a1b2c3" }
```
Paged:
```json
{ "success": true, "data": { "content": [ ], "page": 0, "size": 20, "totalElements": 135, "totalPages": 7 }, "error": null, "traceId": "a1b2c3" }
```
Error:
```json
{
  "success": false, "data": null, "traceId": "a1b2c3",
  "error": {
    "code": "ROOM_NOT_AVAILABLE",
    "message": "Room is not available for a new contract.",
    "details": [ { "field": "roomId", "message": "..." } ]
  }
}
```
- Pagination query params: `page` (0-based, default 0), `size` (default 20, max 100), `sort=field,asc|desc`. Filters are explicit query params (e.g., `status`, `propertyId`, `period`, `q`).
- File downloads (PDF/XLSX) return raw bytes with `Content-Disposition`, **not** the envelope.
- Error codes: `DOMAIN_REASON` in `UPPER_SNAKE_CASE` (e.g., `AUTH_INVALID_CREDENTIALS`, `CONTRACT_OVERLAP`, `INVOICE_ALREADY_PAID`, `METER_READING_DECREASING`). Each service has an `ErrorCode` enum implementing a shared interface from `common-lib`. Generic codes: `VALIDATION_ERROR`, `RESOURCE_NOT_FOUND`, `ACCESS_DENIED`, `UNAUTHENTICATED`, `CONFLICT`, `DOWNSTREAM_UNAVAILABLE`, `INTERNAL_ERROR`.
- One `@RestControllerAdvice` in `common-web` handles everything; **never leak stack traces or SQL errors**.

### 5.3 Layering rules

- Controllers: HTTP only (validation `@Valid`, mapping, auth annotations). **No business logic, no repository access.**
- Services: business rules, transactions (`@Transactional` on service methods; `readOnly = true` for queries).
- **Never expose JPA entities** through controllers or events. Use DTOs (records preferred) + MapStruct.
- Constructor injection via Lombok `@RequiredArgsConstructor`. No field `@Autowired`.
- Lombok: allowed `@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`, `@Slf4j`. On entities **avoid `@Data`/`@EqualsAndHashCode`** (use id-based equals if needed).
- Validation: Bean Validation annotations on request DTOs; business validation in services throwing `BusinessException(ErrorCode)`.
- JPA: `spring.jpa.open-in-view=false`; `ddl-auto=validate`; avoid N+1 (use `@EntityGraph`/fetch joins/DTO projections); lazy by default.

### 5.4 Database & Flyway

- Flyway only: `db/migration/V{n}__{description}.sql`. **Never edit an already-applied migration**; add a new one.
- Tables `snake_case` plural (`rooms`, `meter_readings`); columns `snake_case`.
- Every table has `id UUID PK`, `created_at`, `updated_at`, `created_by`, `updated_by`; add `version BIGINT` (`@Version`) to `contracts`, `invoices`, `rooms`.
- Add indexes for FKs and common filters; add DB-level `UNIQUE`/`CHECK` constraints for invariants (e.g., one reading per room/type/period).
- Each service connects **only** to its own database with its own credentials/URL.

### 5.5 Soft delete & auditing

- Soft delete (`deleted_at TIMESTAMPTZ NULL`) for: properties, rooms, tenants, users (use `@SQLDelete` + `@SQLRestriction("deleted_at IS NULL")`).
- **Financial/legal records are never deleted**: meter readings, invoices, payments, contracts → use status (`CANCELLED`, `TERMINATED`) or reversal entries.
- Auditing: `AuditingEntityListener`; `AuditorAware` reads `X-User-Id` (falls back to `"system"` for schedulers/internal calls). Provide a `BaseEntity` `@MappedSuperclass` in `common-web`.

### 5.6 Documentation & observability

- Springdoc per service at `/swagger-ui.html` and `/v3/api-docs`. Annotate controllers with `@Tag`, operations with `@Operation`, and document error responses. Configure the `bearerAuth` security scheme.
- Actuator: expose only `health`, `info` (and `prometheus` is **not** required). Compose health checks use `/actuator/health`.
- Logging: SLF4J via `@Slf4j`; include `traceId` in MDC pattern; **never log passwords, tokens, ID numbers, or full PII**.

### 5.7 Inter-service HTTP client

Use **OpenFeign** (`spring-cloud-starter-openfeign`) with a shared request interceptor (from `common-web`) that adds `X-Internal-Api-Key` and propagates `X-Request-Id`. Define clients in `client/` package per service. Do not mix with `RestTemplate`.

### 5.8 Security of internal traffic

- Business services are **not published to the host** in the base compose file; only gateway, frontend, and dev tools are.
- `/internal/**` requires header `X-Internal-Api-Key` equal to env `INTERNAL_API_KEY` (checked by a `common-web` filter). Gateway never routes `/internal/**`.
- `docker-compose.override.yml` (dev) publishes service ports for Swagger; **never use it in production**.
- `common-web` auto-configures the security chain: stateless, `/actuator/health|info` and Swagger open, `/internal/**` requires `ROLE_INTERNAL` (granted by the key filter, fail-closed when `INTERNAL_API_KEY` is empty), everything else authenticated. Services open extra paths with `bhms.security.public-paths` (identity uses it for the public `/auth/**` endpoints) or replace the chain by declaring their own `SecurityFilterChain` bean.
- Besides the generic codes in §5.2, `common-lib` defines `METHOD_NOT_ALLOWED` (405) and `UNSUPPORTED_MEDIA_TYPE` (415).

### 5.9 Code quality

- Format with Spotless (Google Java Format or default IntelliJ style, pick one at Phase 0) — `mvn spotless:apply` before commit.
- Prefer `record` for DTOs/events, `Optional` only for return types, no `null` collections.
- Keep methods short; extract domain logic into well-named private methods. No commented-out code.

---

## 6. Authentication & Authorization

### 6.1 Token model

- **Access token**: JWT HS256, TTL `PT15M`, signed with `JWT_SECRET` (≥ 32 random bytes, env only). Claims: `sub` (userId), `email`, `roles` (e.g. `["ADMIN"]`), `jti`, `iat`, `exp`.
- **Refresh token**: opaque random 256-bit string, TTL `P7D`, stored **hashed (SHA-256)** in `refresh_tokens` with `family_id`, `expires_at`, `revoked_at`, `replaced_by`, `user_agent`, `ip`.
  - **Rotation**: each refresh issues a new refresh token and revokes the old one.
  - **Reuse detection**: presenting an already-rotated token revokes the entire family.
  - Logout revokes the current family. Password change/reset revokes all families of the user.
- Passwords: BCrypt (strength 10–12). Policy: ≥ 8 chars, at least 1 letter and 1 digit.
- Brute-force protection: 5 consecutive failed logins → account locked 15 minutes (columns `failed_attempts`, `locked_until`). Return the same `AUTH_INVALID_CREDENTIALS` for unknown email vs wrong password.
- Seed the first `ADMIN` through an `ApplicationRunner` using `ADMIN_SEED_EMAIL` / `ADMIN_SEED_PASSWORD` **only if no admin exists**.

### 6.2 Request flow

1. Browser calls gateway with `Authorization: Bearer <access>`.
2. Gateway `GlobalFilter` verifies signature/expiry (jjwt), **removes any client-sent `X-User-*` headers**, then adds:
   `X-User-Id`, `X-User-Email`, `X-User-Roles` (comma-separated), `X-Request-Id`.
3. Downstream services build a Spring Security `Authentication` from those headers (filter in `common-web`) and authorize with `@PreAuthorize("hasRole('ADMIN')")` etc. Services do not parse JWT.
4. Public (no token) gateway paths: `POST /api/v1/auth/login`, `/auth/google`, `/auth/refresh`, `/auth/forgot-password`, `/auth/reset-password`. Everything else requires a valid token.

### 6.3 Authorization rules

- `ADMIN`: all endpoints.
- `TENANT`: only `/me` style endpoints and resources they own. **Always enforce ownership in the service layer** (e.g., invoice `tenantUserId == X-User-Id`; incident `reportedByUserId == X-User-Id`; contract's primary tenant `userId == X-User-Id`). Return `404` (not `403`) for resources that belong to others, to avoid leaking existence.
- Never trust `userId`/`tenantId` sent in a body for authorization.

### 6.4 Google sign-in (optional login method)

- Frontend uses Google Identity Services (`@react-oauth/google`) and obtains an **ID token (credential)**.
- Frontend → Next Route Handler `POST /api/auth/google` → gateway `POST /api/v1/auth/google { idToken }`.
- `identity-service` verifies the ID token with `GoogleIdTokenVerifier` (audience = `GOOGLE_CLIENT_ID`, `email_verified == true`).
- **Account linking rule**: Google login succeeds **only if a user with the same verified email already exists** (accounts are created by the admin). On first success, store `auth_providers(user_id, provider='GOOGLE', provider_user_id=sub)`. Unknown email → `AUTH_ACCOUNT_NOT_FOUND`. No self-registration.
- After verification, issue the same access/refresh tokens as password login.
- Env: `GOOGLE_CLIENT_ID` (backend), `NEXT_PUBLIC_GOOGLE_CLIENT_ID` (frontend). If unset, the Google button is hidden and the endpoint returns `AUTH_PROVIDER_DISABLED`.

### 6.5 Account lifecycle

- Admin creates tenant profile in `rental-service`, then optionally "Create account" → `rental → identity POST /internal/users` (role `TENANT`, random temporary password / reset token). Identity publishes `user.account-created`; notification emails a set-password link (`FRONTEND_BASE_URL/reset-password?token=...`).
- Forgot password: `POST /auth/forgot-password` always returns success (no user enumeration); token = random, hashed in DB, TTL 30 min, single use; publishes `user.password-reset-requested`.

### 6.6 CORS

Configured **only at the gateway** (allowed origin = `FRONTEND_BASE_URL`, methods GET/POST/PUT/PATCH/DELETE, headers `Authorization`, `Content-Type`; credentials not required since refresh cookie is handled by Next server-side). Downstream services do not configure CORS.

---

## 7. Domain Model & Business Rules

Notation: `*` = required, `→` = reference by UUID (no FK across DBs).

### 7.1 identity-service

- `users`: id, `email*` (unique), `password_hash`, `full_name*`, `phone`, `role*` (`ADMIN|TENANT`), `status*` (`ACTIVE|DISABLED`), `avatar_public_id`, `avatar_url`, `failed_attempts`, `locked_until`, `last_login_at`, audit + soft delete.
- `refresh_tokens`, `password_reset_tokens`, `auth_providers` as described in §6.

### 7.2 property-service

- `properties`: id, `code*` (unique, short, e.g. `NT01`), `name*`, `address*`, `ward`, `district`, `province`, `description`,
  `electricity_unit_price*` (VND/kWh), `water_unit_price*` (VND/m³),
  `bank_id` (VietQR bank code/BIN, e.g. `VCB`), `bank_account_no`, `bank_account_name`, audit + soft delete.
- `rooms`: id, `property_id*`, `code*` (unique per property), `floor`, `area_m2`, `base_price*`, `deposit_default`, `max_occupants*`, `status*` (`AVAILABLE|OCCUPIED|MAINTENANCE`), `description`, `version`, audit + soft delete.
- `room_images`: id, room_id, `public_id*`, `url*`, `sort_order`, `is_cover`.
- `amenities` (master list: air-conditioner, water heater, fridge, bed, wardrobe, balcony…) and `room_amenities` (M:N).
- `property_services`: id, property_id, `name*` (internet, trash, parking, cleaning…), `fee*` (fixed VND/month), `active`.
- `room_services`: room_id, property_service_id, `enabled` (per-room toggle; default enabled = false unless set).

Rules:
- Room `status` is **system-controlled** (`AVAILABLE ↔ OCCUPIED` by rental). Admin may manually toggle only `AVAILABLE ↔ MAINTENANCE`, and **not** while `OCCUPIED`.
- A room/property with an `ACTIVE` contract cannot be soft-deleted (rental is asked via internal check or the status `OCCUPIED` is used as the guard).
- Changing property unit prices affects **future** invoices only (invoices snapshot prices).

### 7.3 rental-service

- `tenants`: id, `full_name*`, `phone*`, `email`, `date_of_birth`, `gender`, `id_number*` (CCCD, unique among non-deleted), `id_issue_date`, `id_issue_place`, `permanent_address`, `occupation`, `emergency_contact_name`, `emergency_contact_phone`, `emergency_contact_relation`, `id_front_public_id`, `id_back_public_id` (**private** Cloudinary assets), `user_id` (→ identity, nullable until account created), audit + soft delete.
- `contracts`: id, `contract_no*` (unique, `HD-YYYYMM-0001`), `room_id*`, `property_id*`, snapshots (`room_code`, `property_name`, `property_address`), `primary_tenant_id*`, `start_date*`, `end_date*`, `monthly_rent*`, `deposit_amount*`, `payment_due_day`? (not used — due date computed from issue date, see §7.4), `initial_electric_index*`, `initial_water_index*`, `status*` (`DRAFT|ACTIVE|EXPIRED|TERMINATED`), `terminated_at`, `termination_reason`, `deposit_refund_amount`, `deposit_refund_note`, `terms` (text), `version`, audit.
- `contract_occupants`: contract_id, tenant_id, `role` (`PRIMARY|OCCUPANT`), `moved_in_at`, `moved_out_at`.
- `contract_renewals`: id, contract_id, `previous_end_date`, `new_end_date`, `new_monthly_rent` (nullable), `note`, audit.
- `incidents`: id, `room_id*`, `property_id*`, `reported_by_user_id*`, `tenant_id`, snapshots (`room_code`, `reporter_name`), `title*`, `description*`, `category` (`ELECTRICITY|WATER|FURNITURE|INTERNET|SECURITY|OTHER`), `priority` (`LOW|MEDIUM|HIGH|URGENT`), `status*` (`OPEN|IN_PROGRESS|RESOLVED|CLOSED|REJECTED`), `resolved_at`, `resolution_note`, audit.
- `incident_images`: incident_id, public_id, url. `incident_comments`: incident_id, author_user_id, author_name, content, created_at.

Rules:
- **One `ACTIVE` contract per room.** Overlapping date ranges for the same room → `CONTRACT_OVERLAP`.
- Lifecycle: `DRAFT → ACTIVE → (EXPIRED | TERMINATED)`.
  - `activate`: validates room `AVAILABLE`, calls property to set `OCCUPIED`, publishes `contract.activated`.
  - `renew`: only `ACTIVE`; `new_end_date > current end_date`; optional new rent (applies to future invoices).
  - `terminate`: sets `TERMINATED`, records refund info, sets room `AVAILABLE` via property, publishes `contract.terminated`. Admin is reminded to record the final meter readings and issue the final invoice.
  - A daily scheduler marks `ACTIVE` contracts past `end_date` as `EXPIRED` **only if** no renewal; room remains `OCCUPIED` until admin terminates (prevents silent room release). Admin gets `contract.expiring-soon` at 30 and 7 days before `end_date`.
- Occupants count must not exceed room `max_occupants` (fetched at activation).
- Incident status transitions: `OPEN → IN_PROGRESS → RESOLVED → CLOSED`; `OPEN|IN_PROGRESS → REJECTED`; tenant may add comments and images while not `CLOSED/REJECTED`. Only `ADMIN` changes status. A tenant can create incidents **only** for the room of their own `ACTIVE` contract.
- Contract PDF: generated on demand from a text template with `{{placeholders}}` stored in `resources/templates/contract-template.txt`, rendered with OpenPDF.

### 7.4 billing-service

- `meter_readings`: id, `property_id*`, `room_id*`, `contract_id*`, `meter_type*` (`ELECTRIC|WATER`), `period*` (`YYYY-MM`), `previous_index*`, `current_index*`, `usage*` (computed), `photo_public_id`, `photo_url`, `recorded_by`, `note`. **UNIQUE (room_id, meter_type, period)**.
- `invoices`: id, `invoice_no*` (unique, `INV-YYYYMM-0001`; generated via DB sequence/counter table per month), `contract_id*`, `room_id`, `property_id`, `tenant_id`, `tenant_user_id`, snapshots (`room_code`, `property_name`, `tenant_name`, `tenant_email`), `period*`, `issue_date`, `due_date`, `status*` (`DRAFT|ISSUED|PARTIALLY_PAID|PAID|OVERDUE|CANCELLED`), `subtotal`, `total_amount`, `paid_amount`, `balance` (computed = total − paid), `bank_id`, `bank_account_no`, `bank_account_name` (snapshots for QR), `note`, `version`, audit. **UNIQUE (contract_id, period)** among non-cancelled invoices.
- `invoice_items`: id, invoice_id, `type*` (`RENT|ELECTRIC|WATER|SERVICE|ADJUSTMENT`), `description*`, `quantity`, `unit_price`, `amount*`, `meter_reading_id`.
- `payments`: id, invoice_id, `amount*` (> 0), `method*` (`CASH|BANK_TRANSFER`), `paid_at*`, `reference`, `note`, `confirmed_by*`, `status` (`CONFIRMED|VOIDED`), `voided_by`, `void_reason`.
- `billing_settings` (single row/config): `payment_due_days` (default 5), `generate_day_of_month` (default 1), reminder offsets.

Calculation rules (billing period `M`, **billed in arrears** — rent and utilities for month `M` are invoiced at the start of `M+1`):
- `RENT` = contract `monthly_rent` (full month; **no proration in MVP** — admin can add an `ADJUSTMENT` line, positive or negative, on a `DRAFT` invoice).
- `ELECTRIC` = `usage_kWh × property.electricity_unit_price` (flat rate).
- `WATER` = `usage_m3 × property.water_unit_price`.
- `SERVICE` = one line per enabled room service, fixed monthly fee.
- Prices/fees are **snapshotted into invoice items** at generation time.
- `total_amount = Σ items.amount` (must be ≥ 0).

Meter reading rules:
- `current_index ≥ previous_index`, otherwise `METER_READING_DECREASING`. Allow override only with an explicit `meterReplaced=true` flag plus a `note` (usage then must be entered explicitly).
- `previous_index` = last reading of the same type for that contract, or contract `initial_*_index` for the first one. Readings that are already linked to a non-cancelled invoice are **immutable**.

Invoice workflow:
- `DRAFT` (editable: items, adjustments, note) → `ISSUED` (immutable, `issue_date` set, `due_date = issue_date + payment_due_days`, publishes `invoice.issued`).
- Payments allowed on `ISSUED | PARTIALLY_PAID | OVERDUE`. After each payment: `paid_amount` recalculated from `CONFIRMED` payments → `PARTIALLY_PAID` or `PAID`. Reject overpayment (`PAYMENT_EXCEEDS_BALANCE`). Voiding a payment recalculates status. Publishes `payment.confirmed`.
- `OVERDUE` is set by the daily scheduler when `due_date < today` and balance > 0.
- `CANCELLED` allowed on `DRAFT|ISSUED` with **no confirmed payments**; frees the `(contract, period)` slot.
- Debt = Σ `balance` of invoices in `ISSUED|PARTIALLY_PAID|OVERDUE`.

VietQR:
- URL template: `https://img.vietqr.io/image/{BANK_ID}-{ACCOUNT_NO}-compact2.png?amount={balance}&addInfo={invoice_no}&accountName={urlEncodedName}`.
- Transfer note = `invoice_no` (so admin can reconcile manually). Backend builds the URL (`GET /invoices/{id}/payment-qr`), frontend renders `<img>`. In the invoice PDF, try to embed the image with a short timeout; on failure print the bank details as text.

Schedulers (Spring `@Scheduled`, zone `Asia/Ho_Chi_Minh`, single instance — no ShedLock):
| Job | Cron (default) | Behavior |
|---|---|---|
| Generate invoices | day `generate_day_of_month` 01:00 | For previous period, for every active contract **that has both meter readings**, create a `DRAFT` invoice. Skip contracts with an existing invoice for that period (idempotent). Publish `invoice.generation-summary` to admin listing created and **skipped (missing readings)** contracts. Manual trigger: `POST /invoices/generate?period=YYYY-MM`. |
| Mark overdue | daily 00:30 | Update statuses; publish `invoice.overdue` on the first overdue day, then every 3 days. |
| Due-soon reminder | daily 08:00 | Publish `invoice.due-soon` for invoices due in 2 days. |
| Contract expiry (in rental) | daily 08:30 | Publish `contract.expiring-soon` at 30 and 7 days; mark expired as described in §7.3. |

Reports (billing): revenue by month (paid amounts by `paid_at`), revenue by property, debt list (per tenant/room, aging buckets 1–7/8–30/>30 days), Excel export of both.

### 7.5 notification-service

- `notifications`: id, `user_id*`, `type*`, `title*`, `content*`, `payload` (JSONB with ids/links), `read_at`, `created_at`.
- `email_logs`: id, `recipient*`, `subject*`, `template`, `status` (`SENT|FAILED`), `error`, `attempts`, `event_id`, `created_at`.
- `processed_events`: `event_id` PK (idempotency).

Rules: consume events idempotently (skip if `event_id` already processed). Email sending is asynchronous with up to 3 retries then logged as `FAILED`; email failure **must not** block in-app notification creation. Email templates: Thymeleaf HTML in `resources/templates/email/` (Vietnamese content).

---

## 8. API Inventory

All paths below are prefixed with `/api/v1`. Roles: **A** = ADMIN, **T** = TENANT, **P** = public. Agents must follow these paths; propose changes before deviating.

### 8.1 identity-service

| Method & Path | Role | Notes |
|---|---|---|
| `POST /auth/login` | P | `{email, password}` → `{accessToken, refreshToken, expiresIn, user}` |
| `POST /auth/google` | P | `{idToken}` (§6.4) |
| `POST /auth/refresh` | P | `{refreshToken}` → rotated tokens |
| `POST /auth/logout` | A,T | `{refreshToken}` |
| `POST /auth/forgot-password` / `POST /auth/reset-password` | P | |
| `GET /auth/me` | A,T | current user profile |
| `PATCH /users/me`, `PUT /users/me/password` | A,T | |
| `GET /users`, `POST /users`, `PATCH /users/{id}`, `PATCH /users/{id}/status` | A | |
| `POST /media/signatures` | A,T | §10 |
| `GET /media/private-url?publicId=` | A | short-lived signed URL for private assets |
| *internal* `POST /internal/users`, `GET /internal/users/{id}`, `GET /internal/users?role=ADMIN` | — | |

### 8.2 property-service

| Method & Path | Role |
|---|---|
| `GET/POST /properties`, `GET/PATCH/DELETE /properties/{id}` | A |
| `GET/POST /properties/{id}/rooms`, `GET/PATCH/DELETE /rooms/{id}`, `PATCH /rooms/{id}/status` | A |
| `POST /rooms/{id}/images`, `DELETE /rooms/{id}/images/{imageId}`, `PATCH /rooms/{id}/images/{imageId}/cover` | A |
| `GET/POST /properties/{id}/services`, `PATCH/DELETE /properties/{id}/services/{serviceId}` | A |
| `PUT /rooms/{id}/services` (set enabled services) | A |
| `GET/POST/PATCH/DELETE /amenities` | A |
| `GET /properties/stats/occupancy?propertyId=` (total / occupied / available / maintenance / rate) | A |
| *internal* `GET /internal/rooms/{id}`, `PATCH /internal/rooms/{id}/status`, `GET /internal/rooms/{id}/pricing` | — |

Room list filters: `propertyId`, `status`, `q`, `minPrice`, `maxPrice`, `floor`.

### 8.3 rental-service

| Method & Path | Role |
|---|---|
| `GET/POST /tenants`, `GET/PATCH/DELETE /tenants/{id}`, `POST /tenants/{id}/account` | A |
| `GET /tenants/me` | T |
| `GET/POST /contracts`, `GET/PATCH /contracts/{id}` (PATCH only in `DRAFT`) | A |
| `POST /contracts/{id}/activate`, `/renew`, `/terminate` | A |
| `POST /contracts/{id}/occupants`, `DELETE /contracts/{id}/occupants/{tenantId}` | A |
| `GET /contracts/{id}/pdf` | A, T (own) |
| `GET /contracts/me` | T |
| `GET/POST /incidents` (T: own only; A: all, filter by `status`, `propertyId`, `roomId`) | A,T |
| `GET /incidents/{id}`, `POST /incidents/{id}/comments`, `POST /incidents/{id}/images` | A,T (own) |
| `PATCH /incidents/{id}/status` | A |
| *internal* `GET /internal/contracts/active`, `GET /internal/contracts/{id}` | — |

### 8.4 billing-service

| Method & Path | Role |
|---|---|
| `GET /meter-readings/pending?propertyId=&period=` (rooms that still need readings, with previous index) | A |
| `GET /meter-readings?propertyId=&roomId=&period=`, `POST /meter-readings`, `POST /meter-readings/batch`, `PATCH /meter-readings/{id}` | A |
| `GET /invoices` (filters: `period`, `status`, `propertyId`, `roomId`, `q`), `GET /invoices/{id}` | A |
| `POST /invoices` (manual), `PATCH /invoices/{id}` (DRAFT only), `POST /invoices/generate?period=` | A |
| `POST /invoices/{id}/issue`, `POST /invoices/{id}/cancel` | A |
| `GET /invoices/{id}/pdf`, `GET /invoices/{id}/payment-qr` | A, T (own) |
| `GET /invoices/me`, `GET /invoices/me/{id}` | T |
| `POST /invoices/{id}/payments`, `GET /invoices/{id}/payments`, `POST /payments/{id}/void` | A |
| `GET /reports/revenue`, `GET /reports/debts`, `GET /reports/export/revenue.xlsx`, `GET /reports/export/debts.xlsx` | A |

### 8.5 notification-service

| Method & Path | Role |
|---|---|
| `GET /notifications` (own, paged, filter `unread=true`), `GET /notifications/unread-count` | A,T |
| `PATCH /notifications/{id}/read`, `POST /notifications/read-all` | A,T |
| `GET /notifications/email-logs` | A |

In-app delivery is **polling**: frontend refetches `unread-count` every 30 s (`refetchInterval`). SSE/WebSocket are out of scope.

---

## 9. Event Catalog (RabbitMQ)

- Exchange: `bhms.events` (type `topic`, durable). Routing keys = event names below.
- Notification queues: `notification.<event-name>` bound by routing key; each has a DLQ `notification.<event-name>.dlq` (dead-letter exchange `bhms.events.dlx`). Max 3 delivery attempts (Spring AMQP retry), then DLQ.
- Serialization: JSON (Jackson), `JavaTimeModule`, ISO dates.
- Envelope (record in `common-lib`):

```json
{
  "eventId": "uuid", "eventType": "invoice.issued", "version": 1,
  "occurredAt": "2026-03-01T01:05:00Z", "producer": "billing-service",
  "payload": { }
}
```

- **Fat events**: payload carries everything the consumer needs (recipient `userId`, `email`, names, amounts, room code, deep link path) so consumers need no callbacks, except resolving admin recipients (§4.2).
- Publish **after** the DB transaction commits (`@TransactionalEventListener(AFTER_COMMIT)` → publisher). Accept at-least-once delivery; consumers must be idempotent.
- Never remove or rename payload fields in-place; add fields, bump `version` for breaking changes.

| Routing key | Producer | Target | Effect |
|---|---|---|---|
| `user.account-created` | identity | tenant | email with set-password link |
| `user.password-reset-requested` | identity | user | email with reset link |
| `contract.activated` | rental | tenant | in-app + email |
| `contract.expiring-soon` | rental | admin (+ tenant) | in-app (+ email) |
| `contract.terminated` | rental | tenant | in-app + email |
| `incident.created` | rental | admin | in-app (+ email) |
| `incident.status-changed` | rental | tenant | in-app + email |
| `invoice.issued` | billing | tenant | in-app + email (with link to invoice) |
| `invoice.due-soon` / `invoice.overdue` | billing | tenant (+ admin for overdue) | in-app + email |
| `invoice.generation-summary` | billing | admin | in-app (created / skipped list) |
| `payment.confirmed` | billing | tenant | in-app + email (receipt) |

---

## 10. Media Handling (Cloudinary)

**Flow (signed direct upload):**

1. Frontend calls `POST /api/v1/media/signatures` with `{ purpose }`.
2. Backend (identity-service, `media` package) validates that the caller's role is allowed for the `purpose`, builds the params to sign, signs with the Cloudinary API secret and returns `{ cloudName, apiKey, timestamp, signature, folder, type, allowedFormats }`.
3. Browser uploads **directly** to `https://api.cloudinary.com/v1_1/{cloudName}/image/upload` with `file` + exactly the signed params.
4. Browser sends the resulting `public_id` and `secure_url` to the owning service (e.g., `POST /rooms/{id}/images`), which stores them. **The backend never receives the file bytes.**

| `purpose` | Folder | Delivery `type` | Allowed roles |
|---|---|---|---|
| `AVATAR` | `bhms/{env}/avatars` | `upload` | A, T |
| `ROOM_IMAGE` | `bhms/{env}/rooms` | `upload` | A |
| `INCIDENT_IMAGE` | `bhms/{env}/incidents` | `upload` | A, T |
| `METER_PHOTO` | `bhms/{env}/meters` | `upload` | A |
| `ID_DOCUMENT` | `bhms/{env}/id-documents` | **`authenticated`** (private) | A |

Rules:
- Sign `folder`, `timestamp`, `type`, `allowed_formats` (`jpg,jpeg,png,webp`). Validate max size (5 MB) and MIME type on the client **and** reject oversized public IDs/URLs not under the expected folder when saving.
- **Never** use unsigned upload presets. API secret stays server-side only (`CLOUDINARY_API_SECRET`); the browser only receives cloud name, API key, signature.
- Private assets (`ID_DOCUMENT`) are shown via `GET /media/private-url?publicId=` which returns a short-lived signed delivery URL (≈ 5 min), ADMIN only. Do not store private URLs.
- Services validate that submitted `publicId` begins with the expected folder prefix for that feature before saving.
- Best-effort deletion of replaced/removed assets with the Cloudinary uploader `destroy`; failures are logged, not fatal.
- Use Cloudinary URL transformations for thumbnails (`c_fill,w_400,h_300,f_auto,q_auto`) in the frontend helper; do not pre-generate variants.

---

## 11. Frontend Standards

### 11.1 Structure (`frontend/`)

```
src/
├── app/
│   ├── (auth)/login | forgot-password | reset-password
│   ├── (admin)/admin/   dashboard | properties | rooms | tenants | contracts | meter-readings | invoices | incidents | reports | notifications | settings
│   ├── (tenant)/tenant/ home | contract | invoices | incidents | notifications | profile
│   ├── api/auth/        login | refresh | logout | google   (route.ts Route Handlers)
│   ├── layout.tsx, not-found.tsx, error.tsx
├── components/
│   ├── ui/              # shadcn/ui generated components (don't hand-edit unless necessary)
│   ├── layout/          # AdminSidebar, TenantBottomNav, Topbar, NotificationBell
│   └── shared/          # DataTable, ConfirmDialog, MoneyText, StatusBadge, ImageUploader, EmptyState, PageHeader
├── features/<feature>/
│   ├── api.ts           # Axios calls (pure functions)
│   ├── queries.ts       # query keys + useXxx hooks (TanStack Query)
│   ├── schemas.ts       # Zod schemas + inferred types
│   └── components/      # feature-specific components
├── lib/                 # axios.ts, query-client.ts, cloudinary.ts, format.ts (VND/date), env.ts, messages.vi.ts, utils.ts
├── stores/              # auth-store.ts, ui-store.ts (Zustand)
├── types/generated/     # openapi-typescript output per service (DO NOT edit by hand)
└── proxy.ts             # route guard (Next.js 16 name for middleware; checks refresh-cookie presence only)
```

- Server Components by default; add `"use client"` only for interactivity (forms, tables with state, charts).
- Role-based layouts: `(admin)` requires `ADMIN`; `(tenant)` requires `TENANT`. Wrong role → redirect to own home.

### 11.2 Auth handling (no tokens in `localStorage`)

- **Access token**: kept **in memory** (Zustand `auth-store`, **not persisted**).
- **Refresh token**: stored in an `httpOnly; Secure (prod); SameSite=Lax` cookie, set/read **only** by Next Route Handlers (`/api/auth/login|refresh|logout|google`), which call the gateway server-side (`GATEWAY_URL`).
- On app load: call `/api/auth/refresh` to obtain a fresh access token (silent login). `proxy.ts` only checks the **presence** of the refresh cookie to redirect to `/login`; real authorization is the backend's job.
- Axios instance (`lib/axios.ts`): `baseURL = NEXT_PUBLIC_API_BASE_URL` (gateway, `/api/v1`); request interceptor attaches `Authorization`; response interceptor handles `401` with a **single-flight refresh** (queue concurrent requests), retries once, and on failure clears the store and redirects to `/login`.
- Unwrap the envelope in one place (`lib/axios.ts` or `api.ts` helper): API functions return `data`, and throw a typed `ApiError { code, message, details }` on `success=false`.

### 11.3 State & data fetching

- **Server state → TanStack Query only.** Zustand is limited to auth session and small UI state (sidebar, selected property filter). Do not copy server data into Zustand.
- Query keys via factories: `export const roomKeys = { all: ['rooms'] as const, list: (f) => [...roomKeys.all, 'list', f] as const, detail: (id) => [...roomKeys.all, 'detail', id] as const }`.
- Mutations invalidate affected keys; show `sonner` toasts for success/error (messages in Vietnamese via `error.code` mapping in `messages.vi.ts`).
- No `useEffect` + `fetch` for data loading.

### 11.4 Forms & validation

- React Hook Form + `zodResolver`. Zod schemas mirror backend constraints (lengths, regex, required) and live in `features/<feature>/schemas.ts`. Display field errors from `ApiError.details` via `setError`.
- Use shadcn `Form`, `Input`, `Select`, `Calendar/Popover` (date picker), `Dialog`/`Sheet` for create/edit.
- Money inputs: integer VND with thousand separators; dates `dd/MM/yyyy` via `date-fns` (`vi` locale); money display `Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' })`.

### 11.5 UI/UX

- shadcn/ui + Tailwind; icons `lucide-react`; charts via shadcn chart (Recharts); tables via TanStack Table (server-side pagination/sort/filter synced to URL search params).
- **Responsive is mandatory**: admin sidebar collapses to a drawer on mobile; tables become card lists on small screens; tenant area is mobile-first (bottom navigation).
- Every list page has: loading skeleton, empty state, error state with retry. Destructive actions use `AlertDialog`.
- Status badges with consistent colors (Room: green/blue/amber; Invoice: gray/blue/amber/green/red/neutral; Incident: sky/amber/green/gray/red).
- Accessibility basics: labels on inputs, keyboard-navigable dialogs (shadcn default), sufficient contrast.

### 11.6 Pages (minimum)

- **Admin**: Dashboard (KPI cards: revenue this month, occupancy rate, outstanding debt, open incidents; revenue bar chart 12 months; debt top list) · Properties (CRUD, prices, bank info, services) · Rooms (list/filter, detail with gallery, status) · Tenants (profile, ID images, create account) · Contracts (wizard create, activate/renew/terminate, PDF) · Meter readings (grid per property+period using "pending" endpoint, photo upload) · Invoices (list, generate, edit draft, issue, record payment, QR, PDF) · Incidents (board/list, status, comments) · Reports (filters + Excel download) · Notifications · Account settings.
- **Tenant**: Home (current contract summary, latest invoice, open incidents) · Contract (detail + PDF) · Invoices (list/detail + VietQR + PDF) · Incidents (create with photos, track, comment) · Notifications · Profile (avatar, password).
- Login page includes optional "Sign in with Google" button when `NEXT_PUBLIC_GOOGLE_CLIENT_ID` is set.

### 11.7 Type generation

- Script `pnpm gen:api` runs `openapi-typescript` against each service's `/v3/api-docs` (dev override ports) and writes `src/types/generated/<service>.ts`. Prefer generated types for request/response shapes, but keep Zod schemas for form validation. Re-run after any backend DTO change and commit the output.

### 11.8 Quality gates

`pnpm lint` (ESLint, Next config), `pnpm typecheck` (`tsc --noEmit`), `pnpm build`, Prettier formatting. No `any` (use `unknown` + narrowing). No unused code/imports.

---

## 12. Infrastructure, Configuration & CI

### 12.1 Ports

| Component | Port | Published in base compose? |
|---|---|---|
| frontend | 3000 | yes |
| api-gateway | 8080 | yes |
| identity / property / rental / billing / notification | 8081 / 8082 / 8083 / 8084 / 8085 | **no** (dev override only) |
| PostgreSQL | 5432 | yes (dev) |
| RabbitMQ | 5672, management 15672 | management UI yes (dev) |
| Mailpit/MailHog | SMTP 1025, UI 8025 | yes (dev) |

### 12.2 Docker

- Each service has a multi-stage `Dockerfile` (Maven build → `eclipse-temurin:21-jre` runtime, non-root user, `JAVA_TOOL_OPTIONS=-Xmx256m` default so the whole stack fits on a laptop). Frontend: multi-stage Node build with Next.js `output: 'standalone'`.
- `infra/docker-compose.yml`: postgres (+ init script creating five databases and users), rabbitmq (management image), mailpit, all services, frontend. Use `depends_on` with `condition: service_healthy` and healthchecks (`/actuator/health`, `pg_isready`, `rabbitmq-diagnostics ping`).
- Profile `docker` (`application-docker.yml`) uses service DNS names (`jdbc:postgresql://postgres:5432/property_db`, `rabbitmq`, `http://identity-service:8081`). Default profile points to `localhost` for running from the IDE.

### 12.3 Environment variables (`infra/.env.example`)

```
# Postgres
POSTGRES_USER=bhms
POSTGRES_PASSWORD=change-me
# Security
JWT_SECRET=change-me-at-least-32-random-bytes
JWT_ACCESS_TTL=PT15M
JWT_REFRESH_TTL=P7D
INTERNAL_API_KEY=change-me
ADMIN_SEED_EMAIL=admin@example.com
ADMIN_SEED_PASSWORD=Change-me-123
GOOGLE_CLIENT_ID=
# RabbitMQ
RABBITMQ_DEFAULT_USER=bhms
RABBITMQ_DEFAULT_PASS=change-me
# Mail (dev: mailpit)
SMTP_HOST=mailpit
SMTP_PORT=1025
SMTP_USERNAME=
SMTP_PASSWORD=
MAIL_FROM=no-reply@bhms.local
# Cloudinary
CLOUDINARY_CLOUD_NAME=
CLOUDINARY_API_KEY=
CLOUDINARY_API_SECRET=
# Frontend
FRONTEND_BASE_URL=http://localhost:3000
NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1
GATEWAY_URL=http://api-gateway:8080
NEXT_PUBLIC_GOOGLE_CLIENT_ID=
```

- **Never commit secrets.** `.env` is git-ignored; only `.env.example` with placeholders is committed. Never hardcode credentials in `application.yml` (use `${ENV:default-for-local-only}` for non-secret defaults).

### 12.4 CI (GitHub Actions `.github/workflows/ci.yml`)

- On PR and push to `main`:
  - **backend** job: JDK 21, Maven cache, `mvn -B verify` (runs unit + Testcontainers integration tests; Docker is available on `ubuntu-latest`).
  - **frontend** job: Node LTS, pnpm cache, `pnpm install --frozen-lockfile`, `pnpm lint`, `pnpm typecheck`, `pnpm build`.
- Optional (only when asked): build Docker images and push to GHCR.

### 12.5 Git conventions

- Branches: `main` (always green), `feature/<scope>-<short-desc>`, `fix/<...>`.
- **Conventional Commits** with scope = service or area: `feat(billing): add invoice generation scheduler`, `fix(frontend): refresh token race`, `chore(infra): add mailpit`.
- Small, focused commits; one feature per branch/PR; update README/AGENTS.md when conventions change.

---

## 13. Testing Strategy

| Level | Tooling | Required for |
|---|---|---|
| Unit | JUnit 5 + Mockito + AssertJ | All business rules in services (contract lifecycle, invoice calculation, payment status, meter validation, token rotation) |
| Web slice | `@WebMvcTest` + MockMvc | Validation, error envelope, authorization annotations of important controllers |
| Integration | `@SpringBootTest` + **Testcontainers** (PostgreSQL, RabbitMQ where needed) | Repositories & Flyway migrations, invoice generation, event publish/consume flow |
| Frontend | lint + typecheck + build (mandatory); Vitest + Testing Library for critical utilities/forms (optional) | Format helpers, Zod schemas, auth refresh logic |

Rules:
- Every new business rule in §7 has at least one unit test (happy path + main failure path).
- Use fixed `Clock` beans in services that depend on time (schedulers, overdue logic) to make tests deterministic.
- Tests must not depend on external services (Cloudinary, SMTP, Google, VietQR) — mock them.
- Test names: `methodName_condition_expectedResult`.

---

## 14. Roadmap & Definition of Done

Work **phase by phase**, in order. Check items off (`[x]`) in this file as phases complete. Do not start a phase before the previous one meets its exit criteria.

### Phase 0 — Foundation
- [x] Parent POM, module skeletons, `common-lib`, `common-web` (envelope, exception handler, header auth filter, internal key filter, auditing, request-id).
- [x] `infra/` compose with postgres (5 DBs), rabbitmq, mailpit; `.env.example`; `docker-compose.override.yml`.
- [x] `api-gateway`: routes, CORS, JWT filter, header injection, request-id.
- [x] Frontend scaffold: Next.js + Tailwind + shadcn init, base layouts, axios/query client, auth store, messages module.
- [x] CI workflow; README with run instructions.
- **Exit:** `docker compose up` brings the stack healthy; gateway responds; CI green. *(Not yet verified: the code was written without Maven/pnpm/Docker available. Run `mvn -B verify`, the frontend gates and `docker compose up` once and record the result here.)*

### Phase 1 — Identity & Auth
- [ ] Users, login, refresh rotation + reuse detection, logout, lockout, admin seed, password reset (email event), `GET /auth/me`.
- [ ] Google sign-in (§6.4).
- [ ] Media signature + private URL endpoints.
- [ ] FE: login/forgot/reset pages, Route Handlers for cookies, silent refresh, route guards, admin/tenant shells, profile + avatar upload, admin user management.
- **Exit:** log in as admin, refresh survives page reload, wrong-role redirect works, tests for token rotation.

### Phase 2 — Property
- [ ] Properties (prices, bank info), rooms, amenities, room images, property services & room toggles, occupancy stats.
- [ ] FE: properties/rooms pages with filters, gallery upload, status badges.
- **Exit:** admin manages properties/rooms end-to-end with images on Cloudinary.

### Phase 3 — Rental
- [ ] Tenant profiles (+ private ID images), create tenant account via identity.
- [ ] Contracts: create, activate (room → `OCCUPIED`), occupants, renew, terminate (room → `AVAILABLE`), overlap rules, contract PDF.
- [ ] Tenant "me" endpoints.
- **Exit:** full contract lifecycle works via UI; room statuses stay consistent; PDF displays Vietnamese correctly.

### Phase 4 — Billing
- [ ] Meter readings (+ pending grid, photos, validation).
- [ ] Invoice calculation, draft edit, issue, cancel; payments + void; status transitions; VietQR; invoice PDF (embedded Unicode font).
- [ ] FE: meter-reading grid, invoice list/detail, record payment, tenant invoice view with QR.
- **Exit:** reading → draft invoice → issue → partial/full payment flows verified by tests and UI.

### Phase 5 — Incidents & Notifications
- [ ] Incidents (create with photos, status workflow, comments).
- [ ] RabbitMQ exchange/queues/DLQ; publishers in identity/rental/billing; notification consumers (idempotent), email templates, in-app notifications, email log.
- [ ] FE: notification bell with polling, notification pages, incident pages for both roles.
- **Exit:** events visible in RabbitMQ UI, emails visible in Mailpit, in-app notifications appear for correct users only.

### Phase 6 — Automation, Reports & Polish
- [ ] Schedulers (invoice generation, overdue, reminders, contract expiry) + `billing_settings`.
- [ ] Reports + Excel export; dashboard (FE composition of endpoints).
- [ ] Responsive pass on all pages, empty/error states, Vietnamese copy review.
- [ ] Seed/demo data script, README screenshots, Swagger review, final test pass.
- **Exit:** demo scenario runs from clean `docker compose up` to a paid invoice with zero manual DB edits.

### Optional backlog (only after Phase 6 and with approval)
Vietnam province/district/ward dropdowns using the free `provinces.open-api.vn` API · CSV export · Telegram bot notifications · dark mode.

### Definition of Done (per task/feature)

A task is done only when **all** are true:

1. Code compiles; `mvn -B verify` (backend) and `pnpm lint && pnpm typecheck && pnpm build` (frontend) pass.
2. Business rules from §7 are implemented and covered by tests (§13).
3. DB changes are in a **new** Flyway migration; app boots with `ddl-auto=validate`.
4. Endpoints follow §5 and §8: envelope, pagination, error codes, validation, authorization **and ownership checks**.
5. Swagger annotations present; frontend types regenerated if DTOs changed.
6. No secrets, no PII in logs, no entities in API responses.
7. UI: loading/empty/error states, responsive, Vietnamese text, confirm dialogs for destructive actions.
8. README / this file updated if commands, ports, env vars, or conventions changed.
9. Conventional Commit messages; the work was verified by actually running it (not just compiling) whenever the environment allows.

---

## 15. Agent Working Rules

### 15.1 Always

- Read §2, §5, §7 before touching a service; follow the existing patterns in neighboring code.
- Work in the **current roadmap phase** only; mention anything you notice out of scope instead of building it.
- Make the smallest change that fully solves the task; keep PRs focused.
- Validate input at the boundary; enforce authorization and ownership in the service layer.
- Run the relevant build/test commands before declaring completion and report the result honestly (including failures you could not fix).
- Keep generated code consistent with naming, package structure, and response conventions in this file.

### 15.2 Ask the human BEFORE you

- Add a **new microservice**, message broker, cache (Redis), or any infrastructure component.
- Add a **non-trivial dependency** (anything not listed in §2) or upgrade a major version.
- Change **authentication/authorization design**, token lifetimes, or the gateway trust model.
- Change an **event contract** (§9), a public **API path/shape** (§8), or the **data ownership** between services (§4).
- Introduce cross-service database access, shared databases, or distributed transactions.
- Delete or rewrite existing Flyway migrations, or perform destructive data operations.
- Implement anything listed in §1.4 (out of scope).

### 15.3 Never

- Commit secrets, `.env`, API keys, or real personal data (fake data only).
- Edit applied Flyway migrations; use `ddl-auto=update/create`.
- Return JPA entities from controllers; use `@Data` on entities; use `double/float` for money.
- Store tokens in `localStorage`/`sessionStorage`; expose the Cloudinary API secret to the browser; use unsigned upload presets.
- Join across service databases, or call other services at read time just to render list rows (use snapshots).
- Trust client-provided user/tenant IDs for authorization; trust `X-User-*` headers anywhere except behind the gateway.
- Swallow exceptions silently; log sensitive data; leave `TODO` for security-relevant logic.
- Hand-edit generated files (`types/generated/**`, shadcn `components/ui/**` except intentional customization).
- Over-engineer: no Hexagonal/CQRS/event sourcing/generic frameworks. Prefer the simplest design that satisfies §7.

### 15.4 Assumptions (change here if the team decides otherwise)

- Team of 2–4 students, roughly 10–12 weeks; phases above map to ~1–2 weeks each.
- Billing in arrears (invoice for month `M` issued at the beginning of `M+1`).
- Single currency (VND), single timezone (`Asia/Ho_Chi_Minh`), Vietnamese-only UI.
- Only the primary contract holder receives invoices and has a login; co-occupants are records without accounts unless the admin creates one.
- Media signature/private-URL endpoints live in `identity-service` to avoid a seventh service; if media logic grows, propose extracting a `media` module (ask first).

*Last updated: Phase 0 completed (pending first full build/run verification).*
