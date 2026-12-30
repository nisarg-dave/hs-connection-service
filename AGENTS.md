# hs-connection-service

Hunter Seeker Connection Service. Private recruiter-to-candidate network. Not a job board.

Both Seekers and Hunters sign up on their own. A Seeker invites an existing Hunter by exact email, the Hunter accepts or declines in-app, and the Seeker manages their private list with notes and tags.

## Teaching mode

Nisarg hand-writes core domain, service, and controller logic to practise DI, SOLID, and design patterns. He is new to Spring Boot (background: Java servlets).

- Do not create or edit files for core logic (domain models, ports, services, controllers, JPA entities, migrations, DTOs) unless he explicitly asks.
- Plumbing (build config, CI, Docker, Testcontainers), explanations, and reviews are fine.
- Use `/guide-me` when coaching through design or implementation.

## This service owns

- `users`: `id` (PK, Clerk `sub`), `email`, `first_name`, `last_name`, `role` (`seeker` | `hunter`)
- `connections`: `id`, `hunter_id` (FK → `users.id`), `seeker_id` (FK → `users.id`), `status` (`pending` | `accepted` | `declined`), `notes` (`TEXT`), `tags` (`TEXT[]`, private free-text per Seeker), `created_at`

One `connections` table backs both `/invites` and `/connections`. Notes and tags belong to that Seeker's row and are never shown to Hunters.

## This service does not own

Jobs, job sharing, DMs, public profiles/directory, or email notifications (Resend is out of scope for MVP).

## Invariants

- Open signup for both Seekers and Hunters via Clerk + `POST /onboard`. Only signed-up users exist—no placeholder rows and no email linking.
- AWS HTTP API JWT authorizer at the edge + JWT verification in the service (JWKS). Missing/invalid JWT → `401`. Identity (`sub`, `email`) comes only from the JWT.
- Any authenticated route except `POST /onboard` returns `403` with RFC 9457 `application/problem+json` type `https://hunterseeker.app/problems/not-onboarded` if the caller has no `users` row.
- Wrong role → `403`. Unknown, malformed, wrong-owner, or non-accepted IDs on `/connections/{id}` (and wrong-owner IDs on `/invites/{id}`) → `404` (never leak IDs).
- Invites are Seeker-only by exact email to an existing Hunter. Unknown and Seeker emails both return `404`.
- Duplicate `pending` or `accepted` invite → `409`; `declined` allows a new invite.
- `DELETE /connections/{id}` hard-deletes the row.
- Errors are RFC 9457 `application/problem+json` via one `@RestControllerAdvice`.

## API (this slice)

Source of truth is Linear (`HUN-5` through `HUN-9`). Do not invent extra routes.

| Route | Who |
| --- | --- |
| `POST /onboard` `{firstName, lastName, role}` | Caller |
| `GET /me` | Caller |
| `POST /invites` `{email}` | Seeker |
| `GET /invites` | Hunter (`pending` only) |
| `PATCH /invites/{id}` `{status}` | Hunter (`accepted` \| `declined`) |
| `GET /connections` | Seeker (`accepted` only) |
| `PATCH /connections/{id}` `{notes, tags}` | Seeker (`accepted` only) |
| `DELETE /connections/{id}` | Seeker (`accepted` only, hard delete) |

## Stack & Architecture

- Java 25 (Temurin) + Spring Boot 4.2.0, Gradle Kotlin DSL (`./gradlew build`).
- Package: `com.hunterseeker.connection`. Repo: `hs-connection-service`.
- Single-module Hexagonal (Ports & Adapters): `domain/` (pure Java models/enums), `application/port/in/` & `application/port/out/` (interfaces), `application/service/` (plain Java use-case services), `adapter/in/web/` (`@RestController`s, DTO records, `@RestControllerAdvice`), `adapter/out/persistence/` (JPA `@Entity` classes, Spring Data repos, port adapters), and `config/` (Spring Security + bean wiring). No Spring or JPA imports in `domain/` or `application/`.
- Spring Web, Validation, Spring Data JPA/Hibernate, PostgreSQL 19, Flyway (`ddl-auto=validate`), Testcontainers, Actuator, Spring Security OAuth2 Resource Server (Clerk JWT/JWKS).

Conventions live in `.cursor/rules/java-spring.mdc`. Privacy invariants live in `.cursor/rules/privacy.mdc`.

## Linear

- [HUN-9](https://linear.app/hunter-seeker/issue/HUN-9) User signs up and signs in
- [HUN-5](https://linear.app/hunter-seeker/issue/HUN-5) Seeker invites Hunter by email
- [HUN-6](https://linear.app/hunter-seeker/issue/HUN-6) Hunter accepts or declines an invite
- [HUN-7](https://linear.app/hunter-seeker/issue/HUN-7) Seeker adds notes and tags
- [HUN-8](https://linear.app/hunter-seeker/issue/HUN-8) Seeker lists and removes connections
- [HUN-15](https://linear.app/hunter-seeker/issue/HUN-15) CI, local Postgres, and Testcontainers