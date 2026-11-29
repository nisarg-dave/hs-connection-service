# hs-connection-service

Hunter Seeker Connection Service. Private recruiter-to-candidate network. Not a job board.

A Seeker (recruiter) invites people they met in person. Those people become Hunters on that Seeker's private list. Jobs and DMs live in other services later.

## Teaching mode

Nisarg hand-writes core domain, service, and controller logic to practise DI, SOLID, and design patterns.

- Agents must not write those method bodies unless he explicitly asks.
- Agents may do plumbing (build config, CI, Docker, Testcontainers setup, migration scaffolding on request), explain, and review.
- When asked to implement core logic, sketch types and method signatures, leave every body as `TODO`, and explain just enough syntax.

pstack workflow: `/architect` sketches types and signatures and leaves the bodies as `TODO`. Nisarg writes the bodies. Then `/interrogate` reviews them.

## This service owns

- `Person`: `id`, `name`, `email` (unique, case-insensitive), `role` (`seeker` | `hunter`), `clerkUserId` (nullable, unique when set), `createdAt`
- `Invite`: `id`, `seekerPersonId`, `inviteePersonId`, `status` (`pending` | `accepted` | `declined` | `removed`), `displayName` (per-invite), `note`, `tags`, `createdAt`

Notes, tags, and `displayName` sit on the Invite row, never on Person. Two Seekers can invite the same email and never see each other's CRM.

## This service does not own

Jobs, job sharing, interest/inbox for jobs, DMs, rich profiles, a people directory, or a User Service. Do not add those endpoints or tables here.

## Invariants

- Recruiter-initiated only. No Hunter `POST /invites`. No "connect with me".
- No people search or directory. No `GET /people`. List filters apply to the caller's own Invite rows only.
- Other Seeker's invite/connection ids → **404**, not 403 (do not leak that the row exists).
- Hunter hitting Seeker CRM routes (notes, tags, `GET /connections`) → **403**. Hunters never receive note/tag fields.
- Missing/invalid Clerk JWT → **401**. Role comes from Person, not from the request body.
- Self-invite → **400**. Status conflict (for example accept when not pending) → **409**.
- Email is the join key between an invited Person and a later Clerk account. Do not create a second Person on Hunter signup; link `clerkUserId` by case-insensitive email. Signup never auto-accepts invites. Accept and decline are explicit Hunter actions (HUN-6).
- A Seeker editing a contact's name changes only that Invite's `displayName`. It never touches the shared `Person`. Email can change only while the invite is pending and the Hunter has no `clerkUserId`.
- Same email invited by two Seekers is two Invite rows.

## API conventions (every endpoint)

- Errors are RFC 9457 `application/problem+json`, mapped in one `@RestControllerAdvice`. Validation failures are **400** with an `errors` array of `{field, message}`.
- Ids are UUIDs. A malformed or unknown id, or another user's id, returns **404**, never 400.
- The role check runs before any lookup, so a wrong-role token gets **403** whatever the id.
- Trim every string input before validating it.
- Store emails lowercased and compare them case-insensitively everywhere.
- Unknown JSON fields return **400** (`spring.jackson.deserialization.fail-on-unknown-properties=true`).
- Per-endpoint status codes and limits are in each ticket's Technical AC in Linear.

## API (this slice)

Source of truth is Linear technical AC on HUN-5 through HUN-9. Do not invent extra routes.

| Route | Who |
| --- | --- |
| `POST /invites` `{name, email}` | Seeker |
| `GET /invites/inbox` | Hunter |
| `POST /invites/:id/accept` | Hunter |
| `POST /invites/:id/decline` | Hunter |
| `GET /connections`, `GET /connections/:id` | Seeker |
| `PATCH /connections/:id` | Seeker (`displayName`; email only if pending and no `clerkUserId`) |
| `DELETE /connections/:id` | Seeker (sets `removed`, does not delete Person) |
| `PUT /connections/:id/note` | Seeker |
| `PUT /connections/:id/tags` | Seeker |
| `GET /me` | caller |

## Stack

- Java 25 (Temurin) + Spring Boot 4.2.0
- Gradle Kotlin DSL. Run with `./gradlew build`. Do not install a global Gradle.
- Package / artifact: `com.hunterseeker.connection`. GitHub repo: `hs-connection-service`.
- Spring Web, Validation, Spring Data JPA/Hibernate, PostgreSQL, Flyway, Testcontainers, Actuator.
- Spring Security OAuth2 Resource Server comes later, to validate Clerk JWTs.
- Feature packages (`person/`, `invite/`, `connection/`), each with controller / service / repository.

Conventions live in `.cursor/rules/java-spring.mdc`. Privacy invariants live in `.cursor/rules/privacy.mdc`.

## Linear

- [HUN-5](https://linear.app/hunter-seeker/issue/HUN-5) invite
- [HUN-6](https://linear.app/hunter-seeker/issue/HUN-6) accept/decline
- [HUN-8](https://linear.app/hunter-seeker/issue/HUN-8) private network
- [HUN-7](https://linear.app/hunter-seeker/issue/HUN-7) notes/tags
- [HUN-9](https://linear.app/hunter-seeker/issue/HUN-9) thin Person

## Generator sample

The Spring Initializr starter is throwaway. Replace it. Do not extend sample types or routes into the product.

## Review

After a change to invites, connections, Person, notes/tags, or auth, run `/interrogate`.
