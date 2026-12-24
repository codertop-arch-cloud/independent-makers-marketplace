# Spring Boot Lab 02 — Core Entities, DTOs, Services & REST APIs

[← Back to Project README](../README.md)

## 1. Scope

Lab 02 implements the persisted foundation and DTO-based REST APIs for the two core domain modules of **Independent Makers Marketplace**:

- **SellerProfile** (`/api/profiles`) — directory of independent makers/shops.
- **Product** (`/api/listings`) — catalog of handmade product listings owned by sellers.

### Included in Lab 02
- JPA entities with relational mapping in PostgreSQL.
- Spring Data JPA repositories with bound-parameter JPQL queries.
- Separate `CreateRequest`, `ReplaceRequest`, `PatchRequest`, and `Response` DTOs for both resources.
- Constructor-injected service layer with transactional DTO mapping and business rule enforcement.
- REST controllers with exact route and method signatures (`13` endpoints total).
- Bean Validation, error status codes (`201`, `200`, `400`, `404`, `409`), and meaningful error payloads.
- Automated controller slice tests and PostgreSQL integration tests.
- Ready-to-import Postman collection and manual verification checklist.

### Out of Scope (Later Labs)
- Prices and inventory
- Shopping carts, order fulfilment, and checkout
- Authentication and authorization
- Pagination and sorting
- Custom global exception handler (`@RestControllerAdvice`)

---

## 2. Technology and Implementation Overview

| Component | Details |
| --- | --- |
| Java | 17 |
| Spring Boot | 4.2.1 |
| Persistence | Spring Data JPA / Hibernate (ORM 7.4) |
| Database | PostgreSQL (`independent_makers_marketplace`) |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Web Layer | Spring WebMVC (`spring-boot-starter-webmvc`) |
| Build Tool | Maven Wrapper (`./mvnw`) |
| Base Package | `edu.sst.independentmakersmarketplace` |
| Entry Point | `IndependentMakersMarketplaceApplication` |
| Open-in-View | Disabled (`spring.jpa.open-in-view=false`) |

### Package Layout (Lab 02)

```text
src/main/java/edu/sst/independentmakersmarketplace/
├── IndependentMakersMarketplaceApplication.java
├── controller/
│   ├── ProductController.java
│   └── SellerProfileController.java
├── dto/
│   ├── ProductCreateRequest.java
│   ├── ProductPatchRequest.java
│   ├── ProductReplaceRequest.java
│   ├── ProductResponse.java
│   ├── SellerProfileCreateRequest.java
│   ├── SellerProfilePatchRequest.java
│   ├── SellerProfileReplaceRequest.java
│   └── SellerProfileResponse.java
├── entity/
│   ├── Product.java
│   └── SellerProfile.java
├── repository/
│   ├── ProductRepository.java
│   └── SellerProfileRepository.java
└── service/
    ├── ProductService.java
    └── SellerProfileService.java
```

---

## 3. Database Tables and JPA Relationships

Hibernate manages schema creation/updates with `spring.jpa.hibernate.ddl-auto=update`.

### `seller_profiles` (`SellerProfile`)

| Field (Java) | Column / Mapping | Constraints |
| --- | --- | --- |
| `id` (`Long`) | `id` (`IDENTITY`) | Primary key, auto-generated |
| `shopName` (`String`) | `shop_name` | `@NotBlank`, `nullable = false` |
| `contactEmail` (`String`) | `contact_email` | `@NotBlank`, `@Email`, `nullable = false`, `unique = true` |
| `shopDescription` (`String`) | `shop_description` | `@NotBlank`, `nullable = false` |
| `makerCategories` (`Set<String>`) | Element collection table `seller_maker_categories` | Join column `seller_id`, value column `category` |

### `products` (`Product`)

| Field (Java) | Column / Mapping | Constraints |
| --- | --- | --- |
| `id` (`Long`) | `id` (`IDENTITY`) | Primary key, auto-generated |
| `productName` (`String`) | `product_name` | `@NotBlank`, `nullable = false` |
| `description` (`String`) | `description` | `@NotBlank`, `nullable = false` |
| `categoryTags` (`Set<String>`) | Element collection table `product_category_tags` | Join column `product_id`, value column `tag` |
| `seller` (`SellerProfile`) | `seller_id` (FK → `seller_profiles.id`) | `@NotNull`, `@ManyToOne(fetch = FetchType.LAZY)`, `nullable = false` |

### Relationship Summary

- **One-to-many / many-to-one (unidirectional from `Product`):** A `SellerProfile` can own multiple `Product` listings. Every `Product` holds a required foreign key `seller_id` referencing an existing `SellerProfile`.
- **Element collections:** `makerCategories` is stored in `seller_maker_categories` (`seller_id`, `category`) and `categoryTags` is stored in `product_category_tags` (`product_id`, `tag`).

---

## 4. Repository Methods and Custom JPQL Queries

Both repository interfaces extend `JpaRepository<Entity, Long>` and reuse inherited methods (`saveAndFlush`, `findById`, `findAll`, `existsById`). Explicit `@Query` annotations preserve the required assignment method names while referencing the actual entity field names, using bound parameters (`:email`, `:tag`, `:ownerId`) with no string concatenation.

### `SellerProfileRepository`

```java
public interface SellerProfileRepository extends JpaRepository<SellerProfile, Long> {

    @Query("SELECT s FROM SellerProfile s WHERE LOWER(s.contactEmail) = LOWER(:email)")
    Optional<SellerProfile> findByEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT DISTINCT s FROM SellerProfile s JOIN s.makerCategories c WHERE LOWER(c) = LOWER(:tag)")
    List<SellerProfile> findDistinctByTag(@Param("tag") String tag);
}
```

| Method | Purpose | Mapping Note |
| --- | --- | --- |
| `findByEmailIgnoreCase(String email)` | Duplicate email check (case-insensitive) | Queries `s.contactEmail` explicitly |
| `findDistinctByTag(String tag)` | Exact case-insensitive maker category match | Joins `s.makerCategories` with `DISTINCT` |

### `ProductRepository`

```java
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT DISTINCT p FROM Product p JOIN p.categoryTags t WHERE LOWER(t) = LOWER(:tag)")
    List<Product> findDistinctByTag(@Param("tag") String tag);

    @Query("SELECT p FROM Product p WHERE p.seller.id = :ownerId")
    List<Product> findByOwner_Id(@Param("ownerId") Long ownerId);
}
```

| Method | Purpose | Mapping Note |
| --- | --- | --- |
| `findDistinctByTag(String tag)` | Exact case-insensitive product tag match | Joins `p.categoryTags` with `DISTINCT` |
| `findByOwner_Id(Long ownerId)` | Retrieve listings owned by a seller | Queries `p.seller.id` explicitly |

---

## 5. DTO Design Decisions

All eight DTO classes live in `edu.sst.independentmakersmarketplace.dto`:

| Resource | DTO Class | Role |
| --- | --- | --- |
| `SellerProfile` | `SellerProfileCreateRequest` | Validates required fields for `POST /api/profiles` |
| `SellerProfile` | `SellerProfileReplaceRequest` | Validates complete editable state for `PUT /api/profiles/{id}` |
| `SellerProfile` | `SellerProfilePatchRequest` | Allows partial updates for `PATCH /api/profiles/{id}` |
| `SellerProfile` | `SellerProfileResponse` | Exposes `id`, `shopName`, `contactEmail`, `shopDescription`, `makerCategories` |
| `Product` | `ProductCreateRequest` | Validates required fields and `sellerId` for `POST /api/listings` |
| `Product` | `ProductReplaceRequest` | Validates complete editable state and `sellerId` for `PUT /api/listings/{id}` |
| `Product` | `ProductPatchRequest` | Allows partial updates for `PATCH /api/listings/{id}` |
| `Product` | `ProductResponse` | Exposes `id`, `productName`, `description`, `categoryTags`, `sellerId`, `sellerShopName` |

### Key Design Choices
- **Entities stay out of controllers:** Controllers accept request DTOs and return response DTOs exclusively; JPA entities remain in the service and persistence layers.
- **No client-supplied IDs on writes:** Request DTOs omit `id`, ensuring generated IDs are always preserved during creates and updates.
- **Flat seller summary on `ProductResponse`:** Exposing `sellerId` and `sellerShopName` provides useful seller context without serializing a nested `SellerProfile` entity or triggering lazy-loading issues (`spring.jpa.open-in-view=false`).
- **Validation annotations:**
  - Create and Replace DTOs require `@NotBlank` on required strings, `@Email` on `contactEmail`, `@NotNull` on `sellerId`, and `@NotBlank` on elements inside `makerCategories` / `categoryTags`.
  - Patch DTOs use `@Pattern(regexp = ".*\\S.*")` (allows `null`, rejects blank strings), `@Email` on `contactEmail`, and `@NotBlank` on collection elements.
- **Defensive copying & trimming:** Response DTOs copy sets into `LinkedHashSet` instances. Services trim string values and tag entries; omitted/null collections on create or replace normalize to an empty set.
- **No Lombok:** Standard Java classes with constructors, getters, and setters keep the codebase straightforward and dependency-free.

---

## 6. Service-Layer Implementation

Both services use `@Service` and constructor injection, keeping all business logic and entity-to-DTO mapping out of controllers.

### `SellerProfileService`
- Methods: `create`, `findAll`, `findById`, `replace`, `patch`, `searchByTag`.
- Runs write operations inside `@Transactional` and read operations inside `@Transactional(readOnly = true)` so lazy element collections are safely mapped before returning DTOs.
- Checks duplicate emails case-insensitively with `findByEmailIgnoreCase` before saving (allowing a profile to keep its own email on `PUT` or `PATCH`), and uses `saveAndFlush` wrapped in a `DataIntegrityViolationException` catch returning `409 Conflict` as a safety net for concurrent writes.
- Rejects missing profiles with `404 Not Found` and blank search tags or blank patch values with `400 Bad Request`.

### `ProductService`
- Methods: `create`, `findAll`, `findById`, `replace`, `patch`, `searchByTag`, `findByOwnerId`.
- Verifies that the referenced seller exists before creating a product, replacing a product, reassigning `sellerId` via `PATCH`, or querying `findByOwnerId` (`404 Not Found` if the owner profile does not exist).
- Preserves generated product IDs during `PUT` and `PATCH`.
- Maps `seller.getId()` and `seller.getShopName()` inside the active transaction to avoid lazy-loading exceptions.
- Returns empty lists (`[]`) for lists, searches, or existing owners with no matching products.

---

## 7. REST API Endpoint Reference

### Seller Profiles — `SellerProfileController` (`/api/profiles`)

| HTTP | Endpoint | Java Method | Success Status | Description |
| --- | --- | --- | --- | --- |
| `POST` | `/api/profiles` | `create` | `201 Created` | Create a new seller profile |
| `GET` | `/api/profiles` | `findAll` | `200 OK` | List all seller profiles (`[]` if none) |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` | Retrieve a seller profile by ID |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` | Replace the complete editable state |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` | Partially update supplied fields |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200 OK` | Case-insensitive exact maker category search |

### Product Listings — `ProductController` (`/api/listings`)

| HTTP | Endpoint | Java Method | Success Status | Description |
| --- | --- | --- | --- | --- |
| `POST` | `/api/listings` | `create` | `201 Created` | Create a product listing for an existing seller |
| `GET` | `/api/listings` | `findAll` | `200 OK` | List all product listings (`[]` if none) |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` | Retrieve a product listing by ID |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` | Replace the complete editable state |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` | Partially update supplied fields |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200 OK` | Case-insensitive exact category tag search |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` | Retrieve listings owned by an existing seller |

---

## 8. Example Request and Response JSON

### SellerProfile Examples

#### Create Seller Profile — `POST /api/profiles`

Request:
```json
{
  "shopName": "Clay Studio",
  "contactEmail": "clay@example.test",
  "shopDescription": "Makes ceramic kitchenware",
  "makerCategories": ["ceramics"]
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "shopName": "Clay Studio",
  "contactEmail": "clay@example.test",
  "shopDescription": "Makes ceramic kitchenware",
  "makerCategories": ["ceramics"]
}
```

#### Replace Seller Profile — `PUT /api/profiles/1`

Request:
```json
{
  "shopName": "Clay Studio Goods",
  "contactEmail": "clay@example.test",
  "shopDescription": "Wheel-thrown ceramic kitchenware",
  "makerCategories": ["ceramics", "stoneware"]
}
```

Response (`200 OK`):
```json
{
  "id": 1,
  "shopName": "Clay Studio Goods",
  "contactEmail": "clay@example.test",
  "shopDescription": "Wheel-thrown ceramic kitchenware",
  "makerCategories": ["ceramics", "stoneware"]
}
```

#### Patch Seller Profile — `PATCH /api/profiles/1`

Request (`shopName` is explicitly `null`, `contactEmail` and `makerCategories` are omitted — all three remain unchanged):
```json
{
  "shopName": null,
  "shopDescription": "Small-batch ceramic kitchenware"
}
```

Response (`200 OK`):
```json
{
  "id": 1,
  "shopName": "Clay Studio Goods",
  "contactEmail": "clay@example.test",
  "shopDescription": "Small-batch ceramic kitchenware",
  "makerCategories": ["ceramics", "stoneware"]
}
```

#### Search Seller Profiles — `GET /api/profiles/search?tag=CeRaMiCs`

Response (`200 OK`):
```json
[
  {
    "id": 1,
    "shopName": "Clay Studio Goods",
    "contactEmail": "clay@example.test",
    "shopDescription": "Small-batch ceramic kitchenware",
    "makerCategories": ["ceramics", "stoneware"]
  }
]
```

### Product Examples

#### Create Product — `POST /api/listings`

Request:
```json
{
  "productName": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "categoryTags": ["drinkware"],
  "sellerId": 1
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "productName": "Glazed tea mug",
  "description": "Handmade blue stoneware mug",
  "categoryTags": ["drinkware"],
  "sellerId": 1,
  "sellerShopName": "Clay Studio Goods"
}
```

#### Replace Product — `PUT /api/listings/1`

Request:
```json
{
  "productName": "Speckled tea mug",
  "description": "Handmade speckled blue stoneware mug",
  "categoryTags": ["drinkware", "kitchen"],
  "sellerId": 1
}
```

Response (`200 OK`):
```json
{
  "id": 1,
  "productName": "Speckled tea mug",
  "description": "Handmade speckled blue stoneware mug",
  "categoryTags": ["drinkware", "kitchen"],
  "sellerId": 1,
  "sellerShopName": "Clay Studio Goods"
}
```

#### Patch Product — `PATCH /api/listings/1`

Request (`sellerId` is explicitly `null`, `productName` and `categoryTags` are omitted — all three remain unchanged):
```json
{
  "description": "Wheel-thrown blue stoneware tea mug",
  "sellerId": null
}
```

Response (`200 OK`):
```json
{
  "id": 1,
  "productName": "Speckled tea mug",
  "description": "Wheel-thrown blue stoneware tea mug",
  "categoryTags": ["drinkware", "kitchen"],
  "sellerId": 1,
  "sellerShopName": "Clay Studio Goods"
}
```

#### Listings by Owner — `GET /api/listings/by-owner/1`

Response (`200 OK`):
```json
[
  {
    "id": 1,
    "productName": "Speckled tea mug",
    "description": "Wheel-thrown blue stoneware tea mug",
    "categoryTags": ["drinkware", "kitchen"],
    "sellerId": 1,
    "sellerShopName": "Clay Studio Goods"
  }
]
```

#### No-Match Search — `GET /api/listings/search?tag=nonexistent`

Response (`200 OK`):
```json
[]
```

---

## 9. PUT vs PATCH Behaviour & Null-Handling Policy

| Case | `PUT` (Replace) | `PATCH` (Partial Update) |
| --- | --- | --- |
| Required scalar fields (`shopName`, `contactEmail`, `shopDescription`, `productName`, `description`, `sellerId`) | Must all be supplied and valid | Optional; only supplied non-null fields are updated |
| Omitted JSON field | Validation error (`400 Bad Request`) | **Unchanged** (preserves stored value) |
| Explicit `null` JSON field | Validation error (`400 Bad Request`) | **Unchanged** (preserves stored value) |
| Non-null blank string (`""`, `"   "`) | Validation error (`400 Bad Request`) | Validation error (`400 Bad Request`) |
| `makerCategories` / `categoryTags` omitted or `null` | Replaces stored set with `[]` | **Unchanged** (preserves stored set) |
| `makerCategories` / `categoryTags` set to `[]` | Replaces stored set with `[]` | Clears stored set (`[]`) |
| Collection containing blank/null element | Validation error (`400 Bad Request`) | Validation error (`400 Bad Request`) |
| Generated `id` | Preserved | Preserved |

Using standard Java DTO deserialization, both omitted fields and explicit `null` values deserialize as `null` and are consistently treated as **no change** in `PATCH`.

---

## 10. Error Handling and HTTP Status Codes

Lab 02 keeps error handling simple using `ResponseStatusException` and Spring Boot's built-in error controller (no custom `@RestControllerAdvice` global handler).

In `src/main/resources/application.properties` (Spring Boot 4 properties):
```properties
spring.web.error.include-message=always
spring.web.error.include-binding-errors=always
```

| Status Code | Trigger | Example Message / Behaviour |
| --- | --- | --- |
| `201 Created` | Successful `POST` | Returns created response DTO |
| `200 OK` | Successful `GET`, `PUT`, `PATCH` | Returns DTO or JSON array (`[]` for empty lists/searches) |
| `400 Bad Request` | Bean Validation failure, missing/blank `?tag=`, blank `PATCH` field, or blank tag inside set | Includes `message` and `errors` binding details |
| `404 Not Found` | Missing profile ID, missing product ID, or unknown owner on product create/update/`by-owner/{ownerId}` | `"Seller profile not found with id: 999999"` |
| `409 Conflict` | Duplicate `contactEmail` (case-insensitive) on profile create, `PUT`, or `PATCH` | `"A seller profile with contact email '...' already exists"` |

### Example Error Responses (Observed on Live Server)

`GET /api/profiles/999999` (`404 Not Found`):
```json
{
  "timestamp": "2026-12-24T16:22:13.593Z",
  "status": 404,
  "error": "Not Found",
  "message": "Seller profile not found with id: 999999",
  "path": "/api/profiles/999999"
}
```

`POST /api/profiles` with invalid fields (`400 Bad Request`):
```json
{
  "timestamp": "2026-12-24T16:22:13.687Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for object='sellerProfileCreateRequest'. Error count: 3",
  "errors": [
    {
      "field": "shopName",
      "defaultMessage": "Shop name is required"
    },
    {
      "field": "shopDescription",
      "defaultMessage": "Shop description is required"
    },
    {
      "field": "contactEmail",
      "defaultMessage": "Enter a valid email address"
    }
  ],
  "path": "/api/profiles"
}
```

---

## 11. Verification and Test Results

### Automated Tests

Executed with `./mvnw clean test` and `./mvnw clean install` (PostgreSQL running and `DB_PASSWORD` exported):

| Test Class | Type | Tests Run | Result |
| --- | --- | --- | --- |
| `SellerProfileControllerTest` | `@WebMvcTest` (`MockMvc`) | 9 | Passed |
| `ProductControllerTest` | `@WebMvcTest` (`MockMvc`) | 9 | Passed |
| `MarketplaceIntegrationTest` | `@SpringBootTest` + PostgreSQL (`@Transactional` rollback) | 3 | Passed |
| `IndependentmakersmarketplaceApplicationTests` | `@SpringBootTest` | 1 | Passed |
| **Total** | | **22** | **0 failures, 0 errors** |

### Covered Scenarios
- Seller profile creation, retrieval, list, `PUT` replacement, and `PATCH` preservation of omitted/`null` fields.
- Product creation, retrieval, list, `PUT` replacement (including seller reassignment), and `PATCH` preservation of omitted/`null` fields.
- Product-to-seller relationship and flat `sellerId`/`sellerShopName` response mapping (no nested `seller` entity field).
- Mixed-case exact tag search (`findDistinctByTag`) for both profiles and products.
- Owner lookup (`findByOwner_Id`) for existing owners with listings, existing owners with no listings (`[]`), and unknown owners (`404`).
- Empty search results returning `[]`.
- Case-insensitive duplicate `contactEmail` returning `409 Conflict` on `POST`, `PUT`, and `PATCH`, while allowing a profile to keep its own email.
- Invalid input returning `400 Bad Request` (blank fields, invalid email, blank tags, missing `sellerId`, blank search param, blank `PATCH` field).
- Missing profiles, products, and owners returning `404 Not Found`.

### Build & Live Smoke Verification
- `./mvnw clean test` → `BUILD SUCCESS` (`22` passed, `0` failures, `0` errors).
- `./mvnw clean install` → `BUILD SUCCESS` (repackaged jar built and installed to local Maven repository).
- Live startup against PostgreSQL (`--server.port=8081`) confirmed:
  - `GET /api/profiles` and `GET /api/listings` returned `200 OK` with `[]`.
  - `GET /api/profiles/999999` and `GET /api/listings/by-owner/999999` returned `404 Not Found` with `"message"`.
  - Invalid `POST /api/profiles` returned `400 Bad Request` with `"message"` and `"errors"`.

---

## 12. How to Run and Test Lab 02

1. Ensure PostgreSQL is running and configured as described in the [root README](../README.md).
2. Export database credentials in your shell:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/independent_makers_marketplace"
export DB_USERNAME="marketplace_user"
export DB_PASSWORD="<your-password>"
```

3. Run automated tests and build:

```bash
./mvnw clean test
./mvnw clean install
```

4. Start the application:

```bash
./mvnw spring-boot:run
```

5. Import the Postman collection at [`IndependentMakersMarketplace.postman_collection.json`](../IndependentMakersMarketplace.postman_collection.json) (located at the project root) and set `baseUrl` to `http://localhost:8080`.

### Manual Verification Checklist
1. `POST /api/profiles` (Clay Studio, `clay@example.test`, `ceramics`) → `201 Created`.
2. `POST /api/profiles` again with `CLAY@example.test` → `409 Conflict`.
3. `GET /api/profiles` and `GET /api/profiles/{id}` → `200 OK` with DTO fields only.
4. `GET /api/profiles/search?tag=CeRaMiCs` → `200 OK` containing Clay Studio.
5. `GET /api/profiles/search?tag=unknown` → `200 OK` with `[]`.
6. `PUT /api/profiles/{id}` with complete payload → `200 OK`, same `id`.
7. `PATCH /api/profiles/{id}` with one field and one explicit `null` → `200 OK`, other fields preserved.
8. `POST /api/listings` (Glazed tea mug, `drinkware`, valid `sellerId`) → `201 Created`.
9. `GET /api/listings`, `GET /api/listings/{id}`, `GET /api/listings/search?tag=DRINKWARE`, `GET /api/listings/by-owner/{id}` → `200 OK`.
10. `GET /api/listings/by-owner/999999` → `404 Not Found`.
11. `POST /api/listings` with unknown `sellerId` → `404 Not Found`.
12. `POST /api/profiles` with blank name / invalid email → `400 Bad Request`.
13. Restart the app and re-run `GET /api/profiles` and `GET /api/listings` to confirm PostgreSQL persistence.

