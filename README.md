Case Study API · Spring Boot 3

Users · Organizations · Invitations — with normalized search, strict constraints, and a daily auto-expiry job.

<p align="left"> <img alt="Java" src="https://img.shields.io/badge/Java-21-007396?logo=java" /> <img alt="Spring Boot" src="https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot&logoColor=white" /> <img alt="PostgreSQL" src="https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white" /> <img alt="Build" src="https://img.shields.io/badge/Build-Gradle-02303A?logo=gradle" /> <img alt="Migrations" src="https://img.shields.io/badge/Migrations-Flyway-EA4335?logo=flyway" /> <img alt="Docs" src="https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger" /> </p>
Table of Contents

Highlights

Architecture

Tech Stack

Getting Started

API Docs

Key Endpoints

Database & Migrations

Testing

Project Structure

Assumptions

Future Enhancements

License

Highlights

Clean schema ownership: Flyway migrations (V1..V3) + Hibernate ddl-auto=validate

Audit fields on all entities: id (UUID), createdAt, updatedAt, createdBy, updatedBy

Invitation rules

Auto-expire after 7 days (scheduled job)

Single PENDING invite per (user, organization) — enforced at DB level (partial unique index)

Reinvite allowed if last is EXPIRED; blocked if last is REJECTED

Searchable normalized fields with indexes

Health check: /healtz

Simple auditing: supply X-User-Id on write endpoints to populate createdBy/updatedBy

Architecture
API (Controllers)
└── Services (business rules, normalization, audit fields)
└── Repositories (Spring Data JPA)
└── PostgreSQL (Flyway migrations, constraints, partial indexes)
Scheduling: InvitationExpiryJob (daily)
Docs: OpenAPI (checked-in YAML) → Swagger UI

Tech Stack

Runtime: Java 21, Spring Boot 3

Persistence: Spring Data JPA (Hibernate), PostgreSQL 16

Schema: Flyway

Docs: springdoc-openapi (Swagger UI)

Build: Gradle

Getting Started
1) Prereqs

JDK 21+

Docker (for Postgres) — or a local Postgres at localhost:5432

2) Start Postgres (dev)
   docker run --name case-study-postgres -p 5432:5432 \
   -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=case_study \
   -v pgdata_case_study:/var/lib/postgresql/data -d postgres:16

3) App config (dev)

src/main/resources/application.properties

spring.datasource.url=jdbc:postgresql://localhost:5432/case_study
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.jpa.hibernate.ddl-auto=validate
spring.flyway.enabled=true

springdoc.swagger-ui.url=/openapi.yaml

4) Run
   ./gradlew bootRun


Flyway applies migrations on startup

App listens on http://localhost:8080

API Docs

Swagger UI → http://localhost:8080/swagger-ui.html

OpenAPI file → src/main/resources/static/openapi.yaml

You can hit “Try it out” directly in Swagger UI.

Key Endpoints

Health

GET /healtz → ok

Users

POST /users (requires X-User-Id) → create

GET /users/{id}

GET /users/search/by-email?email=...

GET /users/search/by-normalized?q=...&page=&size=

GET /users/{id}/organizations

Organizations

POST /organizations (requires X-User-Id) → create

GET /organizations/{id}

GET /organizations/by-registry?registryNumber=...

GET /organizations/search?normalizedName=&year=&size=&page=&size=

Invitations

POST /invitations?userId=&organizationId=&message= (requires X-User-Id)

Daily job auto-expires PENDING invites older than 7 days

Actor header on writes

Include X-User-Id: <uuid> on POST/PATCH (and DELETE if present) to populate createdBy/updatedBy.

Quick cURL
# Health
curl -s localhost:8080/healtz

# Create user
curl -s -X POST localhost:8080/users \
-H 'Content-Type: application/json' \
-H 'X-User-Id: 00000000-0000-0000-0000-000000000001' \
-d '{"email":"alice@example.com","fullName":"Alice Smith","status":"PENDING"}'

# Create organization
curl -s -X POST localhost:8080/organizations \
-H 'Content-Type: application/json' \
-H 'X-User-Id: 00000000-0000-0000-0000-000000000001' \
-d '{"organizationName":"Acme 42","registryNumber":"ACME42","contactEmail":"ops@acme.com","companySize":"SMALL","yearFounded":2020}'

# Create invitation
curl -s -X POST "localhost:8080/invitations?userId=<USER_ID>&organizationId=<ORG_ID>&message=welcome" \
-H 'X-User-Id: 00000000-0000-0000-0000-000000000001'

Database & Migrations

Migrations live in src/main/resources/db/migration/

V1__create_users.sql

V2__create_organizations_and_memberships.sql

V3__create_invitations.sql

Hibernate runs in validate mode — Flyway is the single source of truth.

Testing

JUnit 5 + (ready for) Testcontainers Postgres

Run all tests:

./gradlew test


Skip tests (e.g., when demoing):

./gradlew build -x test

Project Structure
digitopia.case_study
├─ controller/         # REST endpoints
├─ service/            # Business logic & audit field handling
├─ repository/         # Spring Data JPA repositories
├─ entity/             # JPA entities (+ BaseEntity)
├─ schedule/               # Scheduled job (InvitationExpiryJob)
├─ resources/
│  ├─ db/migration/    # Flyway migrations
│  └─ static/openapi.yaml
└─ ...

Assumptions

createdBy/updatedBy are populated from client header X-User-Id (per optional suggestion). In production this would come from verified identity (JWT/gateway).

Email uniqueness enforced at DB level (case-insensitive unique index recommended via lower(email)).

Normalized names computed via entity lifecycle methods.

RBAC/auth, email sending, and full audit history are out of scope for this submission (kept minimal by design).

Future Enhancements

Spring Security + JWT roles (ADMIN / MANAGER / USER)

Hibernate Envers (or custom log table) for change history

Mail integration for invitation emails (MailHog in dev, SMTP in prod)

More API & repository tests (pagination, validation, edge cases)

Docker Compose for app + DB