# 🚀 INFINITY TECH — Backend RESTful API

[![Java](https://img.shields.io/badge/Java-22-orange.svg?style=for-the-badge&logo=openjdk)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg?style=for-the-badge&logo=springboot)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg?style=for-the-badge&logo=springsecurity)](https://spring.io/projects/spring-security)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue.svg?style=for-the-badge&logo=postgresql)](https://www.postgresql.org/)
[![License](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)

---

## 📌 Overview / نبذة عن المشروع

**INFINITY TECH** is a high-performance, secure backend web service designed to power technology project platforms and portfolio management applications. It provides comprehensive APIs for user authentication, project showcase management, category organization, role-based access control (RBAC), and visitor/user interaction tracking.

**INFINITY TECH** هو منصة برمجية متكاملة (Backend API) مبنية باستخدام **Spring Boot** و **PostgreSQL**. تهدف المنصة إلى إدارات مشاريع التكنولوجيا والشركات، مع توفير نظام مصادقة آمن للغاية، تتبع الزيارات والمشاهدات للمشاريع، وإدارة التصنيفات والمستخدمين بصلاحيات محددة.

---

## ✨ Key Features / المميزات الرئيسية

- 🔐 **Advanced Security & Authentication**:
  - Stateless JWT Authentication (Access Tokens & Refresh Tokens).
  - High-security password hashing using **Argon2** (with BouncyCastle integration).
  - Role-Based Access Control (**RBAC**): `ROLE_USER` and `ROLE_ADMIN`.
  - Automatic Admin Seeding via `AdminSeeder` on application boot.

- 📁 **Project Showcase & Management**:
  - Paginated project retrieval with custom page sizes and page numbers.
  - Slug-based and UUID-based querying.
  - Unique visitor/user view tracking using HTTP cookies (`visitorId`) and database audit logs (`ProjectView`).
  - Personal project dashboard endpoints (`/projects/my-projects`).

- 🏷️ **Category & Tag System**:
  - Hierarchical category management.
  - Admin-only access for creating, editing, and deleting categories (`@PreAuthorize("hasRole('ADMIN')")`).

- 📊 **Unified API Responses & Global Exception Handling**:
  - Standardized JSON response wrapper (`GlobalResponse<T>`).
  - Centralized global exception handler for validation, authentication, and custom runtime exceptions.

- ⚡ **High Performance & Modern Tools**:
  - **MapStruct** for ultra-fast, compile-time DTO entity mapping.
  - **Lombok** to eliminate boilerplate code.
  - Cross-Origin Resource Sharing (**CORS**) configurable for frontend integration.

---

## 🛠️ Tech Stack / التقنيات المستخدمة

| Category / التصنيف | Technology / التقنية |
| :--- | :--- |
| **Language** | Java 22 |
| **Framework** | Spring Boot 3.4 / 4.1 Starters |
| **Security** | Spring Security 6, JJWT (0.12.6), Argon2, BouncyCastle |
| **Database** | PostgreSQL |
| **ORM / Persistence** | Spring Data JPA, Hibernate |
| **DTO Mapper** | MapStruct 1.6.3 |
| **Build Tool** | Apache Maven |
| **Boilerplate Reduction** | Project Lombok |

---

## 📐 Architecture & Database Model / البنية وقاعدة البيانات

The system follows clean layered architecture principles (**Controller - Service - Repository - Entity/DTO**):

```
┌─────────────────────────────────────────────────────────┐
│                   Client / Frontend                     │
└───────────────────────────┬─────────────────────────────┘
                            │ HTTP Requests
                            ▼
┌─────────────────────────────────────────────────────────┐
│                  Security & JWT Filter                  │
└───────────────────────────┬─────────────────────────────┘
                            │ Authenticated Request
                            ▼
┌─────────────────────────────────────────────────────────┐
│                      Controllers                        │
│         (AuthController, ProjectController, etc.)       │
└───────────────────────────┬─────────────────────────────┘
                            │ DTOs / Business Calls
                            ▼
┌─────────────────────────────────────────────────────────┐
│                       Services                          │
│         (AuthService, ProjectService, etc.)             │
└───────────────────────────┬─────────────────────────────┘
                            │ Entities / JPA Methods
                            ▼
┌─────────────────────────────────────────────────────────┐
│                     Repositories                        │
│                   (Spring Data JPA)                     │
└───────────────────────────┬─────────────────────────────┘
                            │ SQL Queries
                            ▼
┌─────────────────────────────────────────────────────────┐
│                   PostgreSQL Database                   │
└─────────────────────────────────────────────────────────┘
```

### Core Entities / الكيانات الأساسية
- **`User`**: Account info, display username, password hash (Argon2), role (`USER` / `ADMIN`), active status, timestamps.
- **`RefreshToken`**: Opaque tokens for refreshing expired JWT access tokens.
- **`Project`**: Title, slug, description, thumbnail URL, status (`DRAFT`, `PUBLISHED`), view counts, timestamps, soft-deletion timestamp.
- **`ProjectView`**: Unique view tracking per user or guest visitor.
- **`ProjectLike`**, **`Comment`**, **`ProjectFile`**, **`Tag`**, **`ProjectTag`**: Rich metadata and user engagement.
- **`Category`**: Category details and relations to projects.
- **`Report`**, **`Message`**, **`UserLink`**: Platform administration and communication tools.

---

## ⚙️ Environment Variables & Configuration / الإعداد والمتغيرات البيئية

Configure the following environment variables or set them in `src/main/resources/application.properties` or your environment:

| Environment Variable | Description | Default / Example |
| :--- | :--- | :--- |
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/infinity_tech_db` |
| `DB_USERNAME` | PostgreSQL database username | `postgres` |
| `DB_PASSWORD` | PostgreSQL database password | `password` |
| `JWT_SECRET` | Base64 / Hex secret key for signing JWTs | `404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970` |
| `ADMIN_EMAIL` | (Optional) Email for auto-created admin account | `admin@infinitytech.com` |
| `ADMIN_PASSWORD` | (Optional) Password for auto-created admin account | `AdminPass123!` |

---

## 🚀 Getting Started / كيفية التشغيل

### 1️⃣ Prerequisites / المتطلبات
- **JDK 22** or higher installed.
- **PostgreSQL 15+** running locally or via Docker.
- **Maven 3.8+** (or use the included `./mvnw` wrapper).

### 2️⃣ Clone & Setup Environment / الاستنساخ وإعداد البيئة

```bash
# Clone the repository
git clone https://github.com/your-username/INFINITY_TECH.git
cd INFINITY_TECH

# Set your environment variables (Linux/macOS)
export DB_URL=jdbc:postgresql://localhost:5432/infinity_tech_db
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret_key_here_must_be_at_least_256_bits
export ADMIN_EMAIL=admin@infinitytech.com
export ADMIN_PASSWORD=SecureAdminPassword123!

# For Windows (PowerShell):
# $env:DB_URL="jdbc:postgresql://localhost:5432/infinity_tech_db"
# $env:DB_USERNAME="postgres"
# $env:DB_PASSWORD="your_password"
# $env:JWT_SECRET="your_jwt_secret_key_here_must_be_at_least_256_bits"
```

### 3️⃣ Build and Run / البناء والتشغيل

```bash
# Compile and run tests
./mvnw clean test

# Run the Spring Boot Application
./mvnw spring-boot:run
```

The application will start at `http://localhost:8080`.

---

## 📡 API Endpoints Reference / دليل نقاط الاتصال

### 1. Authentication (`/auth`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | Public | Register a new user account |
| `POST` | `/auth/login` | Public | Authenticate user & receive Access + Refresh Tokens |
| `POST` | `/auth/refresh` | Public | Request a new JWT Access Token using Refresh Token |

#### Signup Example Request:
```json
POST /auth/signup
Content-Type: application/json

{
  "displayUsername": "john_doe",
  "email": "john@example.com",
  "password": "Password123!"
}
```

#### Login Example Response:
```json
{
  "status": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "d8f7e6c5-4b3a-210f-9e8d-7c6b5a4f3e2d",
    "user": {
      "id": "a0eebc99-9c0b-4ef8-bb6d-6bb9bd380a11",
      "email": "john@example.com",
      "displayUsername": "john_doe",
      "role": "USER"
    }
  },
  "errors": null
}
```

---

### 2. Projects (`/projects`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/projects?page=1&size=5` | Public | Fetch paginated list of public projects |
| `GET` | `/projects/{projectId}` | Public | Fetch details of a project (tracks view count via Cookie/User) |
| `GET` | `/projects/my-projects` | Authenticated | Get currently authenticated user's projects |
| `GET` | `/projects/my-projects/{id}` | Authenticated | Get single project owned by authenticated user |
| `POST` | `/projects` | Authenticated | Create a new project |
| `PUT` | `/projects` | Authenticated | Update an existing project |
| `DELETE` | `/projects` | Authenticated | Delete a project |

---

### 3. Categories (`/categories`)
| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/categories` | Public | List all project categories |
| `POST` | `/categories/addcategory` | Admin (`ROLE_ADMIN`) | Add a new category |
| `PUT` | `/categories` | Admin (`ROLE_ADMIN`) | Update category details |
| `DELETE` | `/categories` | Admin (`ROLE_ADMIN`) | Delete category |

---

## 📦 API Response Format / صيغة الاستجابة

All API endpoints return a standardized `GlobalResponse<T>` JSON envelope:

### Success Response Example:
```json
{
  "status": "success",
  "data": { ... },
  "errors": null
}
```

### Error Response Example:
```json
{
  "status": "error",
  "data": null,
  "errors": [
    {
      "message": "Invalid credentials or user disabled"
    }
  ]
}
```

---

## 📂 Directory Structure / هيكل المشروع

```
INFINITY_TECH/
├── .mvn/                       # Maven Wrapper files
├── src/
│   ├── main/
│   │   ├── java/com/INFINITY_TECH/INFINITY_TECH/
│   │   │   ├── config/          # Web & CORS Configuration
│   │   │   ├── controller/      # REST API Controllers (Auth, Projects, Categories)
│   │   │   ├── DTOs/            # Request and Response Data Transfer Objects
│   │   │   ├── entity/          # JPA Entities & Enums
│   │   │   ├── mapper/          # MapStruct Mapper Interfaces
│   │   │   ├── repository/      # Spring Data JPA Repositories
│   │   │   ├── security/        # JWT Helper, SecurityConfig, UserDetails, Password Config
│   │   │   ├── seeder/          # Database Seeders (AdminSeeder)
│   │   │   ├── service/         # Business Logic Services
│   │   │   └── shared/          # Global Exception Handlers & Standard Response Wrappers
│   │   └── resources/
│   │       └── application.properties # Application Configuration Properties
│   └── test/                    # Unit and Integration Tests
├── mvnw                         # Maven Wrapper script (Unix)
├── mvnw.cmd                     # Maven Wrapper script (Windows)
├── pom.xml                      # Maven Dependencies & Build Configuration
└── README.md                    # Project Documentation
```

---

## 🛡️ Security Highlights / أمان النظام

1. **Argon2 Password Hashing**: Utilizes `Argon2PasswordEncoder` (recommended by OWASP) instead of standard BCrypt for superior resistance against GPU/ASIC cracking attacks.
2. **Stateless JWT Authentication**: Short-lived Access Tokens (15 minutes) paired with Refresh Tokens stored securely in the database.
3. **Role-Based Access Control**: Strict endpoint level security enforced with Spring Security annotations (`@PreAuthorize("hasRole('ADMIN')")`).
4. **Visitor Cookie Privacy**: Uses `HttpOnly` and `SameSite=Lax` cookies for tracking guest project views without compromising user security.

---

## 🤝 Contributing & License

Contributions are welcome! Please open an issue or submit a pull request for any features or improvements.

Distributed under the **MIT License**.
