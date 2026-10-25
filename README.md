<div align="center">

# INFINITY_TECH

### A showcase & portfolio backend for publishing projects, built with Spring Boot

[![Java](https://img.shields.io/badge/Java-22-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![JWT](https://img.shields.io/badge/JWT-Auth-000000?logo=jsonwebtokens&logoColor=white)](https://jwt.io/)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-blue)](#license)

</div>

---

## Overview

**INFINITY_TECH** is the REST backend for a project‑sharing and showcase platform — think of it as a place where creators publish their work (with images, PDFs, and even 3D `STL` model files), organize it by category, and grow an audience through tracked views. It ships with a complete authentication layer (JWT access + rotating refresh tokens, Argon2 password hashing), role‑based authorization, a secure file‑upload pipeline with magic‑number validation, and a clean, layered architecture.

This repository contains the **API server only**. It is designed to pair with a separate frontend (CORS is preconfigured for a Vite dev server at `http://localhost:5173`).

---

## Key Features

- **Authentication & Authorization**
  - Email/password sign‑up and login with JWT access tokens (15‑minute lifetime).
  - Rotating refresh tokens (7‑day lifetime); only a SHA‑256 hash is ever stored in the database.
  - **Argon2** password hashing (Spring Security `Argon2PasswordEncoder` backed by BouncyCastle).
  - Role‑based access control with method security (`@PreAuthorize`) — `ADMIN` and `USER` roles.
  - Automatic admin‑account seeding on startup (configurable via environment variables).

- **Projects**
  - Create projects (start in `DRAFT` status), attach a category, and auto‑generate URL‑safe slugs.
  - Public, paginated browsing of published projects.
  - Authenticated "my projects" listing (N+1‑safe via `@EntityGraph`).
  - Soft deletes and an explicit `PUBLISHED` / `DRAFT` / `ARCHIVED` lifecycle.

- **View Tracking**
  - Per‑project view counting with deduplication for both logged‑in users and anonymous visitors.
  - Anonymous visitors are tracked through a `httpOnly`, `SameSite=Lax` `visitorId` cookie.
  - Denormalized `views_count` counter maintained via a `@Modifying` increment query.

- **Secure File Uploads**
  - Multi‑type support: images (`jpg`/`jpeg`/`png`/`webp`), PDFs, and 3D `STL` models.
  - **Magic‑number sniffing** of the first bytes — never trusts the file extension alone.
  - Per‑project **SHA‑256 deduplication** and per‑type count limits.
  - UUID‑named storage on the local filesystem with path‑traversal protection.

- **Categories**
  - Public listing; admin‑only create, edit, and delete.

- **Consistent API Contract**
  - Uniform `GlobalResponse<T>` envelope (`status`, `data`, `errors`).
  - Centralized global exception handling with sensible HTTP status codes.
  - Bean Validation on every request DTO and validated query parameters.

---

## Tech Stack

| Category | Technology |
| --- | --- |
| Language | Java 22 |
| Framework | Spring Boot 4.1.1 |
| Data Access | Spring Data JPA · Hibernate |
| Security | Spring Security · JWT (JJWT 0.12.6) · Argon2 (BouncyCastle) |
| Database | PostgreSQL |
| Object Mapping | MapStruct 1.6.3 (+ Lombok binding) |
| Boilerplate | Lombok |
| Validation | Spring Boot Validation (Jakarta Bean Validation) |
| Build Tool | Maven |
| Dev Tools | Spring Boot DevTools |

---

## Architecture

The project follows a classic **layered architecture**, with each layer depending only on the one beneath it. Cross‑cutting concerns (security, exception handling, CORS) are isolated in dedicated packages.

```
┌─────────────────────────────────────────────────────────────┐
│                     Controller Layer                         │
│   (AuthController · CategoriesController · ProjectController) │
│   Receives HTTP requests, validates input, returns DTOs     │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                       Service Layer                           │
│  (AuthService · RefreshTokenService · ProjectService ·        │
│   CategoryService · FileStorageService · FileHashService)     │
│   Encapsulates business rules and transactions                │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                    Repository Layer                           │
│   Spring Data JPA interfaces (13 repositories)                │
│   Data access + custom native/modifying queries               │
└──────────────────────────┬──────────────────────────────────┘
                           │
┌──────────────────────────▼──────────────────────────────────┐
│                     Entity Layer                              │
│   JPA entities mapped to PostgreSQL tables                    │
└─────────────────────────────────────────────────────────────┘

 Cross-cutting: security/ · mapper/ · shared/exception/ · config/ · seeder/
```

---

## Project Structure

```
src/main/java/com/INFINITY_TECH/INFINITY_TECH/
├── InfinityTechApplication.java        # Entry point (@SpringBootApplication)
├── config/
│   └── CorsConfig.java                  # CORS configuration
├── controller/
│   ├── AuthController.java
│   ├── CategoriesController.java
│   └── ProjectController.java
├── DTOs/
│   ├── Request/                         # Signup, Login, Refresh, CreateProject, Category
│   └── Response/                        # Login, Refresh, Project, ProjectFile, Category, Paginated
├── entity/
│   ├── Enum/                            # Role, ProjectStatus, ProjectFileType, Report*, Role
│   ├── User.java                        # Implements UserDetails
│   ├── Project.java
│   ├── Category.java
│   ├── Comment.java                     # Threaded + soft delete
│   ├── Message.java                     # User-to-user messaging
│   ├── ProjectFile.java
│   ├── ProjectLike.java + ProjectLikeId.java
│   ├── ProjectTag.java + ProjectTagId.java + Tag.java
│   ├── ProjectView.java
│   ├── RefreshToken.java
│   ├── Report.java                       # Polymorphic reporting
│   └── UserLink.java
├── mapper/
│   ├── ProjectMapper.java                # MapStruct
│   ├── ProjectFileMapper.java
│   └── CategoryMapper.java
├── repository/                          # 13 Spring Data JPA repositories
├── seeder/
│   └── AdminSeeder.java                  # Seeds an admin account on startup
├── security/
│   ├── SecurityConfig.java              # Filter chain, authorization rules
│   ├── JwtAuthFilter.java               # OncePerRequestFilter
│   ├── JwtHelper.java                   # Token generation/validation
│   ├── PasswordConfig.java              # Argon2 encoder bean
│   └── UserDetailsServiceImpl.java
├── service/
│   ├── AuthService.java
│   ├── RefreshTokenService.java         # Rotation + hashing
│   ├── ProjectService.java
│   ├── CategoryService.java
│   ├── FileStorageService.java          # Storage + magic-number validation
│   └── FileHashService.java             # SHA-256
└── shared/
    ├── exception/
    │   ├── CustomResponseException.java
    │   ├── GlobalExceptionResponse.java # @RestControllerAdvice
    │   └── GlobalResponse.java          # Uniform response envelope
    └── _Null.java
```

---

## API Reference

All responses are wrapped in a uniform envelope:

```json
{
  "status": "success",
  "data": { },
  "errors": null
}
```

### Authentication — `/auth`

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/signup` | Public | Register a new `USER` account. |
| `POST` | `/auth/login` | Public | Authenticate and receive access + refresh tokens. |
| `POST` | `/auth/refresh` | Public | Rotate a refresh token; returns new access + refresh tokens. |
| `POST` | `/auth/logout` | Authenticated | Revoke the supplied refresh token. |

**Signup payload**
```json
{
  "username": "johndoe",          // 5–50 chars
  "email": "john@example.com",    // valid email, lowercased & trimmed
  "password": "secret"            // 4–72 chars
}
```

**Login payload / response**
```json
// Request
{ "email": "john@example.com", "password": "secret" }

// Response data
{
  "id": "uuid",
  "username": "johndoe",
  "email": "john@example.com",
  "role": "USER",
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci..."
}
```

### Categories — `/categories`

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/categories` | Public | List all categories. |
| `POST` | `/categories/addcategory` | `ADMIN` | Create a category. |
| `PUT` | `/categories/editcategory/{categoryId}` | `ADMIN` | Update a category. |
| `DELETE` | `/categories/{categoryId}` | `ADMIN` | Delete a category. |

### Projects — `/projects`

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `GET` | `/projects?page=1&size=5` | Public | Paginated list of all projects. |
| `GET` | `/projects/{projectId}` | Public | Get one published project (records a view). |
| `GET` | `/projects/my-projects?page=1&size=10` | Authenticated | Paginated list of the caller's projects. |
| `GET` | `/projects/my-projects/{projectId}` | Authenticated | Get one of the caller's projects (any status). |
| `POST` | `/projects` | Authenticated | Create a new project (starts as `DRAFT`). |
| `POST` | `/projects/{projectId}/files` | Authenticated | Upload a file to a project (`multipart/form-data`). |

**Create project payload**
```json
{
  "title": "My Awesome Project",   // max 200 chars
  "description": "A detailed description.",
  "categoryId": "uuid"
}
```

**File upload** — `multipart/form-data` with a `file` part:
```
POST /projects/{projectId}/files
Content-Type: multipart/form-data; boundary=...
Authorization: Bearer <accessToken>

--boundary
Content-Disposition: form-data; name="file"; filename="render.png"
Content-Type: image/png
<binary>
--boundary--
```

> The first image uploaded to a project is automatically promoted to the project's thumbnail.

---

## Security Model

### JWT Authentication Flow

```
                  ┌─────────────┐   credentials   ┌──────────────┐
  Client ────────►│ POST /login │────────────────►│  AuthService │
                  └─────────────┘                  └──────┬───────┘
                         │                                │ verify (Argon2)
                         │  accessToken (15m)             │
                         │  refreshToken (7d)             │
                  ┌──────▼─────────────────────┐         │
                  │  Client stores tokens       │◄────────┘
                  └──────┬─────────────────────┘
                         │ Authorization: Bearer <accessToken>
                         ▼
                 ┌───────────────┐   extracts email   ┌─────────────────────┐
  Request ─────►│ JwtAuthFilter │───────────────────►│ UserDetailsServiceImpl│
                 └───────┬───────┘                    └─────────────────────┘
                         │ validates token + user.isEnabled()
                         ▼ sets SecurityContext
                   Protected resource
```

- **Access tokens** are HMAC‑signed JWTs with a 15‑minute expiry.
- **Refresh tokens** are 32 random bytes, base64url‑encoded, sent to the client and stored **only as a SHA‑256 hash** in the database.
- **Rotation**: each refresh *revokes* the old token and mints a fresh one.
- **Stateless**: `SessionCreationPolicy.STATELESS` — no server‑side sessions.

### Authorization Rules

| Route pattern | Access |
| --- | --- |
| `POST /auth/signup`, `POST /auth/login`, `POST /auth/refresh` | Public |
| `GET /projects`, `GET /projects/{projectId}`, `GET /categories` | Public |
| `GET /projects/my-projects/**`, `POST /projects/**`, `POST /auth/logout` | Authenticated |
| Category create / update / delete | `ADMIN` (`@PreAuthorize("hasRole('ADMIN')")`) |
| Everything else | Authenticated |

### Password Hashing

Passwords are hashed with **Argon2** via `Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8()` (backed by BouncyCastle's `bcprov-jdk18on`). The raw password is never persisted or logged.

---

## File Upload System

Files are validated by **content (magic numbers)**, not just extensions, and deduplicated per project by SHA‑256 hash.

| Type | Allowed extensions | Max size | Max per project | Storage folder |
| --- | --- | --- | --- | --- |
| `IMAGE` | `jpg`, `jpeg`, `png`, `webp` | 5 MB | 10 | `images/` |
| `PDF` | `pdf` | 20 MB | 3 | `pdf/` |
| `STL` | `stl` | 50 MB | 10 | `stl/` |

- Files are saved to `${UPLOAD_DIR}` with a UUID filename.
- A unique constraint on `(project_id, file_hash)` prevents duplicate uploads to the same project.
- The storage directory is verified with `target.startsWith(dir)` to guard against path traversal.

---

## Error Handling

A central `@RestControllerAdvice` (`GlobalExceptionResponse`) maps exceptions to HTTP status codes and a uniform envelope:

| Exception | HTTP Status | Meaning |
| --- | --- | --- |
| `CustomResponseException` (resource not found) | `404` | Resource doesn't exist |
| `MethodArgumentNotValidException` | `400` | Request body validation failed |
| `ConstraintViolationException` | `400` | Query/param validation failed |
| `CustomResponseException` (bad request) | `400` | Invalid input/logic |
| `CustomResponseException` (duplicate) | `409` | Email/username/file already exists |
| `DataIntegrityViolationException` | `409` | DB constraint violation |
| `AccessDeniedException` | `403` | Insufficient permissions |
| `CustomResponseException` (unauthorized) | `401` | Bad credentials / inactive account |
| `MaxUploadSizeExceededException` | `413` | File too large |
| `NoResourceFoundException` | `404` | Route not found |

---

## Database

The application uses **PostgreSQL** with Hibernate's `ddl-auto=update`, so the schema is generated and evolved from the JPA entities at startup (no Flyway/Liquibase migrations).

**Core tables:** `users`, `projects`, `categories`, `project_files`, `project_views`, `refresh_tokens`, `comments`, `messages`, `project_likes`, `project_tags`, `tags`, `reports`, `user_links`.

Key design notes:
- All primary keys are **UUIDs** (`GenerationType.UUID`).
- **Soft deletes** via `deleted_at` on `Project`, `Comment`, and `Message`.
- `ProjectLike` and `ProjectTag` use **composite embedded IDs**.
- `Comment` is **self‑referential** for threading.
- `ProjectView` holds *either* `user_id` or `visitor_id` (both nullable), deduplicated by native `ON CONFLICT DO NOTHING`.
- `Report` is **polymorphic** — targets a `COMMENT`, `MESSAGE`, or `PROJECT` via `(targetType, targetId)`.
- `ProjectFile` has a unique `(project_id, file_hash)` constraint.
- `views_count` is a **denormalized counter** on `Project`, incremented by a `@Modifying` query.

---

## Getting Started

### Prerequisites

- **JDK 22** or later
- **Maven 3.9+** (or use the bundled `mvnw` wrapper)
- **PostgreSQL 14+** running and reachable
- A base64‑encoded HMAC secret for JWT signing (at least 256 bits)

### 1. Clone the repository

```bash
git clone <repo-url>
cd INFINITY_TECH
```

### 2. Configure environment variables

The application reads all secrets from environment variables. Create them before starting:

| Variable | Required | Description |
| --- | --- | --- |
| `DB_URL` | Yes | JDBC URL, e.g. `jdbc:postgresql://localhost:5432/infinity_tech` |
| `DB_USERNAME` | Yes | PostgreSQL username |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `JWT_SECRET` | Yes | Base64‑encoded HMAC signing key for JWTs |
| `UPLOAD_DIR` | Yes | Absolute path for uploaded file storage |
| `ADMIN_EMAIL` | No | Email for the seeded admin account |
| `ADMIN_PASSWORD` | No | Password for the seeded admin account |

Example (Windows / cmd):
```cmd
set DB_URL=jdbc:postgresql://localhost:5432/infinity_tech
set DB_USERNAME=postgres
set DB_PASSWORD=your_password
set JWT_SECRET=your_base64_encoded_secret
set UPLOAD_DIR=C:\infinity_tech_uploads
set ADMIN_EMAIL=admin@example.com
set ADMIN_PASSWORD=strong_admin_password
```

Example (Linux / macOS):
```bash
export DB_URL="jdbc:postgresql://localhost:5432/infinity_tech"
export DB_USERNAME="postgres"
export DB_PASSWORD="your_password"
export JWT_SECRET="your_base64_encoded_secret"
export UPLOAD_DIR="/var/infinity_tech_uploads"
export ADMIN_EMAIL="admin@example.com"
export ADMIN_PASSWORD="strong_admin_password"
```

> The admin seeder runs on application startup. If `ADMIN_EMAIL` and `ADMIN_PASSWORD` are set and no matching user exists, an `ADMIN` account (username `admin`) is created automatically.

### 3. Build & run

Using the Maven wrapper:

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

Or build a JAR and run it:

```bash
./mvnw clean package
java -jar target/INFINITY_TECH-0.0.1-SNAPSHOT.jar
```

The API will be available at `http://localhost:8080`.

### 4. (Optional) Generate a JWT secret

```bash
# 256-bit base64-encoded secret
openssl rand -base64 64
```

---

## Configuration Reference

Key settings in `src/main/resources/application.properties`:

| Property | Default | Description |
| --- | --- | --- |
| `spring.datasource.url` | `${DB_URL}` | JDBC connection URL |
| `spring.jpa.hibernate.ddl-auto` | `update` | Hibernate schema management |
| `spring.jpa.show-sql` | `true` | Log SQL statements (dev) |
| `jwt.access-token-expiration` | `900000` (15 min) | Access token lifetime (ms) |
| `jwt.refresh-token-expiration` | `604800000` (7 days) | Refresh token lifetime (ms) |
| `app.admin.email` | `${ADMIN_EMAIL:}` | Seeded admin email |
| `app.admin.password` | `${ADMIN_PASSWORD:}` | Seeded admin password |
| `app.upload-dir` | `${UPLOAD_DIR}` | File storage root |
| `spring.servlet.multipart.max-file-size` | `50MB` | Max single file size |
| `spring.servlet.multipart.max-request-size` | `55MB` | Max total request size |

CORS is configured in `CorsConfig` to allow the origin `http://localhost:5173` (a typical Vite dev frontend), standard HTTP methods, and `Authorization` + `Content-Type` headers with credentials.

---

## Roadmap

The data model is broader than the currently exposed API. The following are **modeled as entities and repositories but not yet exposed** via controllers/services:

- **Comments** — threaded with soft delete
- **Likes** — composite‑key user/project relationship
- **Tags** — many‑to‑many project/tag associations
- **Reports** — polymorphic reporting of comments, messages, and projects
- **Messages** — user‑to‑user messaging with read flags and soft delete
- **User links** — social profile links

Also planned:
- File download/serving endpoint for `/files/{id}` (URLs are already generated, the handler is pending).
- Project edit (`PUT`) and delete (`DELETE`) — currently stubs.
- Populating `RefreshToken.deviceInfo` for per‑device session management.
- Migrating schema management to Flyway/Liquibase for versioned migrations.

---

## License

This project is released under the **MIT License**. See the `LICENSE` file for details (add one if not yet present).

---

<div align="center">

**INFINITY_TECH** — backend engineered with Spring Boot.

</div>
