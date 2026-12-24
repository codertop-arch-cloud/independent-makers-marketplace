# Independent Makers Marketplace

A Spring Boot application for managing a directory of independent makers and their catalog of handmade products, backed by PostgreSQL and Spring Data JPA. This repository evolves incrementally across Spring Boot labs, with each lab documented separately under [`docs/`](docs/).

---

## Technology Stack & Requirements

- **Java:** 17
- **Spring Boot:** 4.2.1
- **Build Tool:** Maven Wrapper (`./mvnw`)
- **Database:** PostgreSQL (`independent_makers_marketplace`)
- **Persistence:** Spring Data JPA / Hibernate
- **Validation:** Jakarta Bean Validation
- **Web Layer:** Spring WebMVC
- **Base Package:** `edu.sst.independentmakersmarketplace`

---

## Project Structure

```text
independentmakersmarketplace/
├── README.md
├── docs/
│   └── LAB02.md
├── src/
│   ├── main/
│   └── test/
├── pom.xml
├── mvnw
├── mvnw.cmd
└── IndependentMakersMarketplace.postman_collection.json
```

---

## Project Setup & Database Configuration

### 1. PostgreSQL Setup

1. Install and start PostgreSQL locally on port `5432`.
2. Create the database and a dedicated user (replace `<your-password>` with your own local password):

```sql
CREATE DATABASE independent_makers_marketplace;
CREATE USER marketplace_user WITH PASSWORD '<your-password>';
GRANT ALL PRIVILEGES ON DATABASE independent_makers_marketplace TO marketplace_user;
```

Hibernate uses `spring.jpa.hibernate.ddl-auto=update`, so tables are created and updated automatically when the application starts.

### 2. Environment Variables

Database credentials are externalized in `src/main/resources/application.properties` so no secrets are stored in source control:

| Variable | Default | Description |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/independent_makers_marketplace` | PostgreSQL JDBC URL |
| `DB_USERNAME` | `marketplace_user` | PostgreSQL username |
| `DB_PASSWORD` | *(empty — must be set)* | PostgreSQL password |

Export them in your shell before running tests or starting the server:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/independent_makers_marketplace"
export DB_USERNAME="marketplace_user"
export DB_PASSWORD="<your-password>"
```

### 3. Build, Test, and Run

```bash
# Run all tests (unit/slice + PostgreSQL integration tests)
./mvnw clean test

# Build and install the artifact
./mvnw clean install

# Start the application on http://localhost:8080
./mvnw spring-boot:run
```

---

## Lab Documentation

Each lab has its own standalone document under `docs/`. New labs are added as separate files (for example `docs/LAB03.md`, `docs/LAB04.md`) without modifying or overwriting earlier lab guides.

| Lab | Topic | Documentation | Status |
| --- | --- | --- | --- |
| Lab 02 | Core Entities, DTOs, Services & REST APIs | [docs/LAB02.md](docs/LAB02.md) | Completed |
| Lab 03 | *Upcoming* | `docs/LAB03.md` *(not yet created)* | Upcoming |

---

## Postman Collection

An importable Postman collection for testing the API is available at the project root:

- [IndependentMakersMarketplace.postman_collection.json](IndependentMakersMarketplace.postman_collection.json)
