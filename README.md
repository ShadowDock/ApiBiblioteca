# Library API

REST API for managing a library: authors, books and categories, with pagination, filters and validation.

Built to practice Java and Spring Boot backend development.

##  Tech Stack

- Java 21
- Spring Boot 4 (Web, Data JPA, Validation)
- MySQL 8.4
- Flyway (database migrations)
- Lombok
- Springdoc OpenAPI (Swagger)
- JUnit 5 + Mockito (tests)
- Docker / Podman Compose

## Features

- Full CRUD for authors, books and categories
- Book search with filters (title, author, category) using JPA Specifications
- Pagination and sorting
- Request validation with clear error messages
- Global exception handling (400, 404, 409, 500)
- Business rules (unique ISBN, no deleting authors with books, etc.)
- Unit tests for services and controllers

##  Database

```mermaid
erDiagram
    AUTHOR ||--o{ BOOK : writes
    BOOK }o--o{ CATEGORY : has
    AUTHOR {
        bigint id
        varchar name
        varchar nationality
        date birth_date
    }
    BOOK {
        bigint id
        varchar title
        varchar isbn
        int published_year
        bigint author_id
    }
    CATEGORY {
        bigint id
        varchar name
    }
```

## How to Run

**Requirements:** Java 21 and Docker (or Podman)

```bash
# 1. Clone the repository
git clone git@github.com:ShadowDock/ApiBiblioteca.git
cd ApiBiblioteca

# 2. Start the database
docker compose up -d

# 3. Run the application
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`.
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Endpoints
### Authors

| Method | Endpoint | Description |
|---|---|---|
| GET | `/authors` | List all authors |
| GET | `/authors/{id}` | Find author by id |
| GET | `/authors/{id}/books` | List books of an author |
| POST | `/authors` | Create author |
| PUT | `/authors/{id}` | Update author |
| DELETE | `/authors/{id}` | Delete author (only if it has no books) |

### Books

| Method | Endpoint | Description |
|---|---|---|
| GET | `/books` | Search books with filters and pagination |
| GET | `/books/{id}` | Find book by id |
| POST | `/books` | Create book |
| PUT | `/books/{id}` | Update book |
| DELETE | `/books/{id}` | Delete book |

**Filters for `GET /books`** (all optional):

| Param | Example | Description |
|---|---|---|
| `title` | `dom` | Title contains (case insensitive) |
| `authorId` | `1` | Books by this author |
| `categoryId` | `2` | Books in this category |
| `page` | `0` | Page number (starts at 0) |
| `size` | `10` | Items per page (default: 10) |
| `sort` | `title,asc` | Sort field and direction |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| GET | `/categories` | List all categories |
| GET | `/categories/{id}` | Find category by id |
| POST | `/categories` | Create category |
| PUT | `/categories/{id}` | Update category |
| DELETE | `/categories/{id}` | Delete category (only if no book uses it) |


### Example

```bash
curl "http://localhost:8080/books?title=dom&page=0&size=10&sort=title,asc"
```

## Tests

```bash
./mvnw test
```

## What I Learned

- **Database versioning with Flyway:** writing SQL migrations so the database is the same on any machine, instead of letting Hibernate create tables automatically.
- **JPA relationships:** mapping one-to-many (author → books) and many-to-many (books ↔ categories) with a join table.
- **Layered architecture:** separating controller, service and repository, and using DTOs and mappers so entities are never exposed in the API.
- **Error handling:** creating custom exceptions and a global handler to return clear, consistent error responses (400, 404, 409, 500).
- **Dynamic filters:** using JPA Specifications to combine optional filters without writing one query for each combination.
- **Testing:** writing unit tests with JUnit and Mockito for services, and controller tests with MockMvc to check status codes, validation and JSON responses.