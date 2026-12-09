# Recipe Management Application

A Java 21 and Spring Boot MVC web application for creating, searching, editing and deleting recipes. It uses Thymeleaf server-rendered views, Spring Data JPA and PostgreSQL.

## Architecture

```mermaid
flowchart LR
  Browser --> Security[Spring Security + CSRF]
  Security --> MVC[Controllers + validation]
  MVC --> Service[Transactional service]
  Service --> Repository[Spring Data JPA]
  Repository --> DB[(PostgreSQL)]
  MVC --> Views[Thymeleaf templates]
```

- Controller, service, persistence and presentation responsibilities are separated.
- Viewers can search and read recipes; editors can also create, update and delete them. Authorization is enforced server-side, not just hidden UI controls.
- Form DTO validation rejects blank titles, ingredients and instructions and invalid cooking times.
- Paginated, case-insensitive searches use Spring Data query methods.
- Optimistic locking and version checks detect stale edits.
- Spring Security supplies form login, BCrypt password encoding and CSRF protection.
- The health endpoint enables local startup checks.

## Quick start

Install Docker Desktop or Docker Engine with Compose v2.

```bash
cp .env.example .env
# Change both account passwords in .env before starting.
docker compose up -d --build
```

Open http://localhost:8080 and sign in as editor or viewer using the corresponding password in .env. Add a recipe using the editor account, then search for it as a viewer. The application starts with an empty library. To shut down without deleting database data, run `docker compose down`.

For a local Maven run, provide a running PostgreSQL database, set VIEWER_PASSWORD and EDITOR_PASSWORD, and optionally override DB_URL, DB_USER and DB_PASSWORD. Run `mvn spring-boot:run`.

## Tests

```bash
mvn -B verify
```

The Spring Boot integration tests use H2, Spring Security test utilities and MockMvc to exercise anonymous redirects, role enforcement, CSRF, case-insensitive searches, validation, CRUD, stale updates and missing records. GitHub Actions also builds the Docker image and checks application startup with PostgreSQL.

## Scope and limitations

This is a portfolio demo, not a production service. The two demo users are in-memory accounts with environment-configured passwords. Production deployments would require persistent identity management, TLS, database migration tooling instead of automatic schema updates, a hardened secret store, audit logs and backup policies. The H2 integration tests do not prove identical PostgreSQL behavior; the Docker smoke check verifies startup only. No production traffic, uptime, performance numbers or cloud deployment are claimed.
