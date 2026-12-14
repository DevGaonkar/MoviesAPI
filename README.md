# MoviesAPI

A RESTful Movie Catalog API built with **Spring Boot 4**, **Java 25**, **Spring Data JPA**, and an **H2** in-memory database. It supports full CRUD operations, partial updates (`PATCH`), dynamic search filtering, input validation, and standardized JSON error responses.

---

## Tech Stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.1.1 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Database:** H2 In-Memory Database + H2 Web Console (`spring-boot-h2console`)
- **Build Tool:** Apache Maven (via included Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Testing:** JUnit 5, Mockito, Spring Boot Test (`@SpringBootTest`, `@WebMvcTest`, `MockMvc`)

---

## Project Structure

```text
src/
├── main/
│   ├── java/com/dev/moviesapi/
│   │   ├── MoviesapiApplication.java     # Spring Boot entry point
│   │   ├── Movie.java                    # JPA entity mapped to the "movies" table
│   │   ├── MovieRepository.java          # JpaRepository + JpaSpecificationExecutor
│   │   ├── MovieService.java             # Business logic, validation, dynamic query specs
│   │   ├── MovieController.java          # REST controller (/api/movies)
│   │   ├── MovieRequest.java             # Request DTO for POST / PUT
│   │   ├── MoviePatchRequest.java        # Partial-update DTO for PATCH
│   │   ├── MovieResponse.java            # Response DTO
│   │   ├── GlobalExceptionHandler.java   # Centralized exception-to-HTTP mapping
│   │   ├── ApiError.java                 # Standardized JSON error payload
│   │   ├── InvalidMovieException.java    # Domain validation exception (400)
│   │   └── MovieNotFoundException.java   # Resource not found exception (404)
│   └── resources/
│       └── application.properties        # H2 datasource, H2 console, and JPA settings
└── test/java/com/dev/moviesapi/
    ├── MovieServiceTest.java             # Unit tests for service logic & validation
    ├── MovieControllerTest.java          # WebMvc slice tests for HTTP & error handling
    └── MoviesapiApplicationTests.java    # Full-context CRUD & search integration test
```

---

## Getting Started

### Prerequisites

- **JDK 25** (or newer)
- No separate Maven installation is required — use the included Maven Wrapper (`./mvnw` on macOS/Linux, `.\mvnw.cmd` on Windows).

### 1. Clone the Repository

```bash
git clone https://github.com/DevGaonkar/MoviesAPI.git
cd MoviesAPI
```

### 2. Run the Test Suite

```powershell
# Windows (PowerShell)
.\mvnw.cmd test
```

```bash
# macOS / Linux
./mvnw test
```

### 3. Start the Application

```powershell
# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

```bash
# macOS / Linux
./mvnw spring-boot:run
```

By default, the server starts on **`http://localhost:8080`**.

> **Port already in use?** Pass a custom port:
> ```powershell
> .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
> ```

### 4. Build an Executable JAR (Optional)

```powershell
.\mvnw.cmd package
java -jar target\moviesapi-0.0.1-SNAPSHOT.jar
```

---

## Database & H2 Console

The application uses an in-memory H2 database configured in [`application.properties`](src/main/resources/application.properties), so data resets whenever the application stops.

- **H2 Console URL:** `http://localhost:8080/h2-console`
- **JDBC URL:** `jdbc:h2:mem:moviesdb`
- **Username:** `sa`
- **Password:** *(leave blank)*

---

## API Reference

Base URL: `/api/movies`

### Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `GET` | `/api/movies` | List all movies (sorted by `id` ascending), with optional filters | `200 OK` |
| `GET` | `/api/movies/{id}` | Get a single movie by ID | `200 OK` |
| `POST` | `/api/movies` | Create a new movie (returns `Location` header) | `201 Created` |
| `PUT` | `/api/movies/{id}` | Fully replace an existing movie | `200 OK` |
| `PATCH` | `/api/movies/{id}` | Partially update an existing movie (non-null fields only) | `200 OK` |
| `DELETE` | `/api/movies/{id}` | Delete a movie by ID | `204 No Content` |

### Search Filters (`GET /api/movies`)

All query parameters are optional and can be combined:

| Parameter | Match Behavior |
|---|---|
| `title` | Case-insensitive substring match |
| `director` | Case-insensitive substring match |
| `genre` | Case-insensitive exact match |
| `releaseYear` | Exact integer match |

Example:
```text
GET /api/movies?genre=sci-fi&releaseYear=2014
```

### Request & Validation Rules

Text fields (`title`, `director`, `genre`) are trimmed before saving.

| Field | Type | `POST` / `PUT` | `PATCH` | Constraints |
|---|---|---|---|---|
| `title` | `string` | Required | Optional | Must be non-blank |
| `director` | `string` | Required | Optional | Must be non-blank |
| `genre` | `string` | Required | Optional | Must be non-blank |
| `releaseYear` | `integer` | Required | Optional | Between `1888` and `current year + 5` |
| `rating` | `number` | Optional | Optional | Between `0.0` and `10.0` (stored with scale `1`) |

### Response Format

```json
{
  "id": 1,
  "title": "Inception",
  "director": "Christopher Nolan",
  "genre": "Sci-Fi",
  "releaseYear": 2010,
  "rating": 8.8
}
```

### Error Responses

Errors return a consistent JSON structure (`ApiError`):

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    "title is required",
    "rating must be between 0.0 and 10.0"
  ],
  "timestamp": "2026-12-14T17:33:38.458251300Z"
}
```

- **`400 Bad Request`**: Domain validation failures, malformed/missing JSON body, or invalid parameter types (e.g. `/api/movies/abc`).
- **`404 Not Found`**: Movie ID does not exist (`"Movie not found with id: {id}"`).

---

## Quick Usage Examples

### Using `curl`

```bash
# Create a movie
curl -X POST http://localhost:8080/api/movies \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception","director":"Christopher Nolan","genre":"Sci-Fi","releaseYear":2010,"rating":8.8}'

# List / filter movies
curl "http://localhost:8080/api/movies?genre=sci-fi"

# Partial update
curl -X PATCH http://localhost:8080/api/movies/1 \
  -H "Content-Type: application/json" \
  -d '{"rating":9.0}'

# Full update
curl -X PUT http://localhost:8080/api/movies/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Inception","director":"Christopher Nolan","genre":"Action","releaseYear":2010,"rating":8.9}'

# Delete a movie
curl -X DELETE http://localhost:8080/api/movies/1
```

### Using PowerShell

```powershell
# Create a movie
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/movies `
  -ContentType "application/json" `
  -Body '{"title":"Inception","director":"Christopher Nolan","genre":"Sci-Fi","releaseYear":2010,"rating":8.8}'

# Filter movies
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/movies?title=incept"
```
