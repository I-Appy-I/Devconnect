# DevConnect API — Spring Boot Lab 01 (Group A)

RESTful backend API for **DevConnect**, built with Spring Boot 4.1.2, Spring Data JPA, and PostgreSQL for **Lab 01 (Group A)** (`com.devconnect.DevConnect`).

---

## 1. Group & Architecture Summary

- **Group:** Group A
- **Base Package:** `com.devconnect.DevConnect`
- **Architecture:** Layered architecture (`controller` -> `service` / `mapper` -> `repository` -> `model`) with DTOs strictly enforced at all API boundaries (persistence entities are never accepted or returned by controllers).
- **In-Scope Modules:** `Developer` and `Project` (plus starter `HealthController`).
- **Baseline & Fixes Applied:**
  - Started from Group A starter commit `335aed7`.
  - Fixed `ProjectMember` relationship annotations (`@ManyToOne` on `developer` and `project` instead of invalid `@ManyToMany` with `@JoinColumn`).
  - Added null guard in `Developer.getActiveProjectCount()` when `projectsOwned` is `null`.
  - Fixed JPQL skill lookup in `DeveloperRepository.getDeveloperBySkill` (`LOWER(s.name)` instead of `LOWER(s)`).

---

## 2. Local Setup & Database Configuration

Real credentials are **never committed**. `src/main/resources/application.properties` uses environment-variable placeholders and defaults to the `local` Spring profile (`spring.profiles.default=local`).

### Prerequisites
- Java 17+ (tested on Java 21)
- PostgreSQL running locally (default database: `devconnecta`)

### Option A — Local Profile File (Recommended for Local Dev)
Create a gitignored file at `src/main/resources/application-local.properties`:

```properties
spring.application.name=DevConnect
server.port=8080

spring.datasource.url=jdbc:postgresql://localhost:5432/devconnecta
spring.datasource.username=<your_postgres_username>
spring.datasource.password=<your_postgres_password>
spring.datasource.driver-class-name=org.postgresql.Driver
```

> Note: `src/main/resources/application-local.properties` is listed in `.gitignore`. If port `8080` is occupied on your machine, override `server.port` in `application-local.properties` or set `SERVER_PORT`.

### Option B — Environment Variables
```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnecta
export DB_USERNAME=<your_postgres_username>
export DB_PASSWORD=<your_postgres_password>
export SERVER_PORT=8080
```

### Run & Build
```bash
./mvnw clean test
./mvnw spring-boot:run
```

### Seeded Skills Catalog
When the `skills` table is empty on startup, `SkillDataInitializer` seeds baseline skills so `skillIds` / `techStackIds` can be tested immediately:

| ID | Name | Category |
|----|------|----------|
| 1 | Java | Backend |
| 2 | Spring Boot | Backend |
| 3 | PostgreSQL | Database |
| 4 | React | Frontend |
| 5 | TypeScript | Frontend |
| 6 | Docker | DevOps |
| 7 | Python | Backend |
| 8 | Kubernetes | DevOps |

---

## 3. API Endpoints

### Health Endpoints
| Method | Path | Description | Status Codes |
|--------|------|-------------|--------------|
| `GET` | `/health` | Plain-text health check | `200 OK` |
| `GET` | `/api/v1/status` | JSON application status & timestamp | `200 OK` |

### Developer Endpoints (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|--------|------|-------------|--------------|
| `POST` | `/api/v1/developers` | Create a new developer | `201 Created`, `400 Bad Request`, `404 Not Found` (missing `skillIds`), `409 Conflict` (duplicate email/phone) |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill={name}` | Case-insensitive skill search (`DISTINCT`) | `200 OK` (returns `[]` when no match) |

### Project Endpoints (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|--------|------|-------------|--------------|
| `POST` | `/api/v1/projects` | Create a new project (assigns owner as `OWNER` member) | `201 Created`, `400 Bad Request`, `404 Not Found` (missing `ownerId`/`techStackIds`), `409 Conflict` (duplicate title for owner or duplicate `githubUrl`) |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | Get project by ID | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | Full replacement of project fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | Partial update of project fields | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill={name}` | Case-insensitive tech-stack search (`DISTINCT`) | `200 OK` (returns `[]` when no match) |
| `GET` | `/api/v1/projects/developers/{id}` | Retrieve projects owned by or enrolling a developer | `200 OK`, `404 Not Found` (unknown developer ID) |

---

## 4. DTO Contracts & `PUT` vs `PATCH` Semantics

Server-generated fields (`id`, `createdAt`, `updatedAt`, `joinedAt`) are **never** accepted in request DTOs and remain strictly server-controlled. Related entities are represented using IDs in requests and bounded summary DTOs in responses to avoid nested/recursive JPA entity graphs.

### Developer DTOs (`com.devconnect.DevConnect.dto.developer`)
- **`CreateDeveloperRequestDTO` (`POST`)**: `name` (required), `email` (required, unique), `phoneNumber` (required, E.164 format e.g. `+919876543210`, unique), `bio` (required), `githubUrl` (optional URL), `linkedInUrl` (optional URL), `yearsOfExperience` (required, `0..60`), `skillIds` (`List<Long>`, optional).
- **`UpdateDeveloperRequestDTO` (`PUT`)**: Same updatable fields as create. Replaces all updatable fields; omitted optional fields (`githubUrl`, `linkedInUrl`) are cleared to `null`, and omitted/empty `skillIds` replaces skills with `[]`. Preserves `id` and `createdAt`; updates `updatedAt`.
- **`PatchDeveloperRequestDTO` (`PATCH`)**: All fields optional (`name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds`).
- **`DeveloperResponseDTO` (Single & List Responses)**: `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (`List<String>` sorted skill names), `activeProjectCount` (`int`), `createdAt`, `updatedAt`.
- **`DeveloperSummaryDTO` (Nested Bounded Summary)**: `id`, `name`, `email`.

### Project DTOs (`com.devconnect.DevConnect.dto.project`)
- **`CreateProjectRequestDTO` (`POST`)**: `projectTitle` (required), `description` (required), `githubUrl` (optional URL), `ownerId` (required `Long`), `techStackIds` (`List<Long>`, optional).
- **`UpdateProjectRequestDTO` (`PUT`)**: Replaces all updatable fields (`projectTitle`, `description`, `githubUrl`, `ownerId`, `techStackIds`). Omitted `githubUrl` is cleared to `null`; omitted/empty `techStackIds` replaces tech stack with `[]`. Preserves `id` and `createdAt`.
- **`PatchProjectRequestDTO` (`PATCH`)**: All fields optional (`projectTitle`, `description`, `githubUrl`, `ownerId`, `techStackIds`).
- **`ProjectMemberSummaryDTO` (Nested Bounded Summary)**: `developerId`, `developerName`, `role` (`OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`), `joinedAt`.
- **`ProjectResponseDTO` (Single & List Responses)**: `id`, `projectTitle`, `description`, `githubUrl`, `techStack` (`List<String>` sorted skill names), `owner` (`DeveloperSummaryDTO`), `memberCount` (`int`), `members` (`List<ProjectMemberSummaryDTO>`), `createdAt`.

### Documented `PATCH` Null-Handling Rules
Both `PatchDeveloperRequestDTO` and `PatchProjectRequestDTO` track field presence via setter hooks (`has<Field>()`):
1. **Omitted fields** (`has<Field>() == false`): Always remain **unchanged**.
2. **Explicit `null` on optional/nullable fields** (`githubUrl`, `linkedInUrl`, `yearsOfExperience` on Developer; `githubUrl` on Project): **Clears** the stored value to `null`.
3. **Explicit `null` on collection ID fields** (`skillIds`, `techStackIds`): **Clears** the associated collection to an empty list `[]`.
4. **Explicit `null` (or blank string) on required non-nullable fields** (`name`, `email`, `phoneNumber`, `bio` on Developer; `projectTitle`, `description`, `ownerId` on Project): Rejected with **`400 Bad Request`** to protect database integrity consistently.

---

## 5. Verification Summary

End-to-end verification was executed against local PostgreSQL (`devconnecta`) using the packaged application (`./mvnw clean package` + live HTTP checks):
- **Build & Context Startup:** `DevConnectApplicationTests.contextLoads` passed (`Tests run: 1, Failures: 0, Errors: 0`); `SkillDataInitializer` seeded 8 baseline skills.
- **Developer Flow:** Verified `POST` (`201`), duplicate email/phone conflict (`409`), unknown `skillIds` (`404`), `GET` list (`200`), `GET /{id}` (`200` and `404`), `PUT` full replacement (confirming `createdAt` preserved, `updatedAt` updated, omitted `githubUrl` cleared, `skills` replaced), `PATCH` partial update (confirming untouched fields preserved, explicit `null` clears `linkedInUrl`, explicit `null` on `name` returns `400`, conflicting `email` returns `409`), and skill search (`?skill=java` matched; `?skill=Rust` returned `200 []`).
- **Project Flow:** Verified `POST` (`201` with `owner` summary, `techStack`, and `OWNER` member entry), duplicate project conflict (`409`), unknown `ownerId` (`404`), `GET` list (`200`), `GET /{id}` (`200` and `404`), `PUT` full replacement (`createdAt` preserved, `techStack` replaced), `PATCH` partial update (untouched fields preserved, explicit `null` clears `githubUrl`, explicit `null` on `projectTitle` returns `400`), skill search (`?skill=spring%20boot` matched; `?skill=Haskell` returned `200 []`), and projects-by-developer lookup (`/api/v1/projects/developers/{id}` returned `200` for valid developer and `404` for unknown developer).
- **Persistence Across Restart:** Stopped and restarted the Spring Boot server completely, then re-queried `/api/v1/developers/1` and `/api/v1/projects/1` (`200 OK`) and confirmed all created/updated/patched values and computed `activeProjectCount` persisted in PostgreSQL.
- **DTO Contract Check:** Confirmed JSON responses match DTO schemas with no recursive JPA relationships or leaked fields (e.g., `phoneNumber` excluded from `DeveloperResponseDTO`).
- **Postman Collection:** Included at [`DevConnect_Lab01.postman_collection.json`](DevConnect_Lab01.postman_collection.json).
- **Completion Status:** All Lab 01 requirements for both `Developer` and `Project` modules are complete.
