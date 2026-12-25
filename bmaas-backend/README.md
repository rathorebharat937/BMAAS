# BMAAS Backend

Spring Boot 3.3.5 (Java 21) REST API for the Bug Management and Auto-Assignment System.

## Package Structure (`src/main/java/com/bmaas/`)

| Package | Responsibility |
|---|---|
| `config/` | Configuration properties (`CorsProperties`, `QueueConfigProperties`, `DuplicateDetectionConfigProperties`) & startup seeders |
| `controller/` | REST endpoints (`Auth`, `Project`, `Module`, `Developer`, `DeveloperMetrics`, `Bug`, `SlaRule`) |
| `dto/` | Request/response DTOs grouped by domain (`assignment`, `auth`, `bug`, `developer`, `metrics`, `module`, `project`, `sla`) |
| `entity/` | JPA entities (`User`, `Project`, `Module`, `Developer`, `ModuleDeveloper`, `Bug`, `AssignmentHistory`, `DeveloperMetrics`, `SlaRule`, `EscalationLog`) |
| `exception/` | Custom exceptions and `GlobalExceptionHandler` |
| `repository/` | Spring Data JPA repositories |
| `security/` | `SecurityConfig`, `JwtTokenProvider`, `JwtAuthenticationFilter`, `CustomUserDetailsService` |
| `service/` | Interfaces, implementations (`impl/`), priority queue assignment services, and `duplicate/` TF-IDF detection |

## Key API Groups

- `/api/auth/**` — Register & login (public)
- `/api/projects/**` — Project CRUD & listing
- `/api/modules/**` — Module CRUD, developer mapping & priority queue preview (`GET /api/modules/{moduleId}/developer-queue`)
- `/api/developers/**` — Profiles, linking, assigned work, metrics, workload & leaderboard
- `/api/bugs/**` — Bug CRUD, status transitions, manual assign/unassign, history & duplicate check (`POST /api/bugs/check-duplicates`)
- `/api/sla-rules/**` — SLA rule configuration (`PROJECT_MANAGER` only)

## Local Configuration

Copy the template before starting:

```bash
cp src/main/resources/exampleApplication.yml src/main/resources/application.yml
```

Update your local PostgreSQL credentials and `jwt.secret`. `application.yml` is gitignored.

## Build, Run & Test

```bash
mvn compile          # Compile sources
mvn spring-boot:run  # Start API on http://localhost:8080
mvn test             # Run unit & integration tests
```
