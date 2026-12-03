# Research Paper Service

A REST API for managing research papers: store papers, search them with PostgreSQL full-text search, link papers through citations, and keep a private reading list per user. Access to write operations is protected with JWT.

## Tech stack

- Java 25, Spring Boot 4.2
- Spring Web MVC, Spring Data JPA (Hibernate)
- PostgreSQL (full-text search with `to_tsvector` / `plainto_tsquery`)
- Spring Security with JWT (HS256, stateless)
- Bean Validation, global exception handling
- springdoc-openapi (Swagger UI)
- JUnit 5 and Mockito
- Docker and Docker Compose

## Features

- **Papers:** create, get, delete; filter by year and author with pagination
- **Full-text search:** searches title and abstract, best matches ranked first
- **Citations:** a paper can cite other papers; `related` returns papers it cites plus papers that cite it
- **Authentication:** register and log in to receive a JWT
- **Reading list:** each user has a private list with `UNREAD` / `READ` status
- **Clean errors:** consistent JSON error responses (400, 401, 404, 409)
- **API docs:** Swagger UI with an Authorize button for the JWT

## Getting started

### Prerequisites

- JDK 25
- PostgreSQL running locally

### Database

Create a database named `research_paper_db`. Tables are created automatically on startup (`spring.jpa.hibernate.ddl-auto=update`).

### Configuration

The committed `src/main/resources/application.properties` contains placeholders only. To run locally, create a file named `application.properties` in the project root (next to `pom.xml`). It is git-ignored and overrides the placeholders. Put your real values in it, for example:

```properties
spring.application.name=research-paper-service
spring.datasource.url=jdbc:postgresql://localhost:5432/research_paper_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_DB_PASSWORD
server.port=8081

spring.jpa.hibernate.ddl-auto=update

app.jwt.secret=YOUR_RANDOM_SECRET_AT_LEAST_32_CHARACTERS
app.jwt.expiration-minutes=60
```

Do not commit real passwords or secrets to version control.

### Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs at `http://localhost:8081`. Swagger UI: `http://localhost:8081/swagger-ui.html`.

### Test

```powershell
.\mvnw.cmd test "-Dtest=ResearchPaperServiceTest,ReadingListServiceTest"
```

### Run with Docker

Requires Docker Desktop. Create a `.env` file in the project root:

```
DB_PASSWORD=your-db-password
JWT_SECRET=a-random-secret-of-at-least-32-characters
```

Then build and start the app together with a PostgreSQL 17 container:

```powershell
docker compose up --build
```

- The image is built in two stages: a Maven/JDK stage compiles the jar, and a slim JRE stage runs it.
- The API is available at `http://localhost:8081` (Swagger UI at `/swagger-ui.html`).
- Database data is kept in the `pgdata` Docker volume.
- Stop with `docker compose down` (add `-v` to also delete the database data).
- Stop any locally running copy of the app first, because both use port 8081.

## API overview

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/api/auth/register` | public | Create a user |
| POST | `/api/auth/login` | public | Get a JWT |
| GET | `/api/papers` | public | List papers (`year`, `author`, `page`, `size`) |
| GET | `/api/papers/search?query=...` | public | Full-text search, ranked |
| GET | `/api/papers/{id}` | public | Get one paper |
| GET | `/api/papers/{id}/related` | public | Papers it cites plus papers that cite it |
| POST | `/api/papers` | JWT | Create a paper |
| POST | `/api/papers/{id}/citations/{citedId}` | JWT | Record that paper `id` cites paper `citedId` |
| DELETE | `/api/papers/{id}` | JWT | Delete a paper |
| POST | `/api/reading-list/{paperId}` | JWT | Add a paper to your reading list |
| GET | `/api/reading-list?status=READ` | JWT | Your reading list (optional status filter) |
| PATCH | `/api/reading-list/{paperId}?status=READ` | JWT | Change status |
| DELETE | `/api/reading-list/{paperId}` | JWT | Remove from your list |

## Example usage (PowerShell)

```powershell
# register and log in
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/register -ContentType "application/json" -Body '{"username":"anita","password":"secret123"}'
$res = Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/auth/login -ContentType "application/json" -Body '{"username":"anita","password":"secret123"}'
$h = @{Authorization="Bearer $($res.token)"}

# create a paper
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/papers -Headers $h -ContentType "application/json" -Body '{"title":"Graph Networks Survey","abstractText":"A survey of graph neural networks","authors":"Ravi Kumar","publicationYear":2024,"doi":"10.1/gnn"}'

# search
Invoke-RestMethod "http://localhost:8081/api/papers/search?query=neural%20networks"

# add to reading list
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/reading-list/1 -Headers $h
```

## Error format

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Research paper not found with id 999",
  "timestamp": "2026-12-03T16:04:05.120438"
}
```

| Status | When |
|--------|------|
| 400 | Validation failure, bad parameter, duplicate username, duplicate reading-list entry, self-citation |
| 401 | Missing, invalid or expired token, or wrong login credentials |
| 404 | Paper or reading-list entry not found |
| 409 | Delete blocked because the paper is still referenced (for example, cited by another paper) |

## Project structure

```
src/main/java/com/researchpaper/service/
  config/        SecurityConfig, OpenApiConfig
  controller/    ResearchPaperController, AuthController, ReadingListController
  service/       ResearchPaperService, AuthService, ReadingListService
  repository/    ResearchPaperRepository, UserRepository, ReadingListRepository
  entity/        ResearchPaper, AppUser, ReadingListEntry, ReadingStatus
  dto/           AuthRequest, ReadingListItem
  exception/     ResourceNotFoundException, GlobalExceptionHandler
```

## Design notes

- **Full-text search:** a native PostgreSQL query combines title and abstract into a `tsvector`, matches with `plainto_tsquery`, and orders by `ts_rank`.
- **Citations:** a many-to-many self-join on `ResearchPaper` through the `paper_citations` table. The `related` endpoint merges papers cited by and papers citing a given paper, without duplicates.
- **JWT:** login checks a BCrypt-hashed password and issues a signed token with an expiry. Spring Security validates the token on each request, so the server keeps no sessions.
- **Per-user data:** the reading list uses the username from the token, and every query filters by it, so users cannot see each other's lists. A unique constraint on (username, paper) prevents duplicates.
- **Error handling:** a single `@RestControllerAdvice` maps exceptions to HTTP statuses and a consistent JSON body.

## Possible improvements

- Update endpoint for papers
- Roles (admin vs user) and ownership checks on paper deletion
- Refresh tokens
- Integration tests against a test database
