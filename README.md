# AgroMitra – Organic Farming Guidance System

AgroMitra is a full-stack web application built with **Java Spring Boot**, **MySQL 8.x**, **Maven**, and a responsive **HTML/CSS/JavaScript** frontend. It helps farmers explore organic fertilizers, natural pest control, sustainable farming techniques, and season-wise crop guidance, with a hardened, session-authenticated **Admin Dashboard** supporting full CRUD operations.

## Key Features

- **Home Page (`/`):** Live knowledge base statistics, global search bar, quick-access module cards, and featured guides loaded from MySQL.
- **Organic Fertilizers (`/fertilizers.html`):** Search and filter composts, liquid enhancers, biofertilizers, green manures, and mineral cakes with detailed preparation modals.
- **Natural Pest Control (`/pest-control.html`):** Browse botanical sprays, biological parasitoids, cultural trap crops, and physical traps with target pests and safety precautions.
- **Sustainable Farming Techniques (`/techniques.html`):** Step-by-step guides for drip irrigation, mulching, crop rotation, intercropping, zero-tillage, and rainwater harvesting.
- **Crop Guidance (`/crops.html`):** Filter crops by type and season (`Kharif`, `Rabi`, `Zaid`, `Year-Round`) with linked organic fertilizer and pest-control recommendations.
- **Global Search (`/search.html`):** Cross-module keyword search with category filter tabs (`All`, `Fertilizers`, `Pest Control`, `Techniques`, `Crops`).
- **Admin Dashboard (`/admin-login.html` → `/admin.html`):**
  - Session-based Spring Security authentication with **BCrypt** password hashing.
  - **Session fixation protection** via `SessionAuthenticationStrategy` (`ChangeSessionIdAuthenticationStrategy` + `CsrfAuthenticationStrategy`).
  - **Double-submit cookie CSRF protection** (`XSRF-TOKEN` / `X-XSRF-TOKEN`).
  - **No hardcoded default admin password** — fails safely if initial credentials are missing on an empty database, and never overwrites an existing admin account.
  - In-app **Change Password** modal (`POST /api/auth/change-password`) with strength validation and session rotation.
  - Full Create / Read / Update / Delete across all four modules.

## Screenshot

| Mobile Home View (`390px`) |
| :---: |
| ![AgroMitra Mobile Home](docs/screenshots/mobile-home.png) |

See [docs/screenshots/README.md](docs/screenshots/README.md) for instructions on capturing and adding desktop screenshots.

## Technology Stack

| Layer | Technology |
| :--- | :--- |
| Frontend | HTML5, CSS3 (Responsive Grid/Flexbox), Vanilla ES6 JavaScript |
| Backend | Java 21 (bytecode target; compatible with JDK 21–26), Spring Boot 3.5, Spring Web, Spring Data JPA, Spring Security, Bean Validation |
| Database | MySQL 8.x (runtime & production) / H2 in-memory (automated test scope only) |
| Build Tool | Apache Maven |
| Architecture | REST API (`Controller` → `Service` → `Repository` → `Entity`) |

## Project Structure

```text
├── database/
│   ├── schema.sql              # MySQL 8 DDL schema (required for prod ddl-auto=validate)
│   └── seed.sql                # Sample organic farming records (idempotent)
├── docs/
│   ├── API_DOCUMENTATION.md    # Complete REST API & security reference
│   └── screenshots/            # UI screenshots & capture guide
├── src/main/java/com/agromitra/
│   ├── AgroMitraApplication.java
│   ├── config/                 # SecurityConfig (BCrypt + CSRF + Session), DataInitializer
│   ├── controller/             # REST API controllers
│   ├── dto/                    # Validated request/response records
│   ├── entity/                 # JPA entities
│   ├── exception/              # GlobalExceptionHandler & custom exceptions
│   ├── repository/             # Spring Data JPA repositories
│   └── service/                # Business logic, AuthService, search & stats
├── src/main/resources/
│   ├── application.properties              # Base / local dev config (MySQL)
│   ├── application-prod.properties         # Hardened production profile (ddl-auto=validate)
│   ├── application-local.properties.example# Git-safe template for local overrides
│   └── static/                             # HTML pages, CSS theme, modular JS, SVG assets
├── src/test/
│   ├── java/com/agromitra/     # Integration & security unit tests
│   └── resources/application.properties    # H2 test-only config
├── .gitignore
├── LICENSE
├── pom.xml
└── README.md
```

## Prerequisites

- **JDK 21+**
- **Apache Maven 3.9+**
- **MySQL 8.x**

---

## Database Setup (Least-Privilege User)

Avoid running AgroMitra with the MySQL `root` account. Create a dedicated database and application user:

```sql
CREATE DATABASE IF NOT EXISTS agromitra_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE USER 'agromitra_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_STRONG_PASSWORD';

-- Minimum privileges for production (with ddl-auto=validate after importing schema.sql)
GRANT SELECT, INSERT, UPDATE, DELETE ON agromitra_db.* TO 'agromitra_app'@'localhost';

-- If using local dev auto-DDL (ddl-auto=update), also grant schema privileges in dev only:
-- GRANT CREATE, ALTER, INDEX, REFERENCES ON agromitra_db.* TO 'agromitra_app'@'localhost';

FLUSH PRIVILEGES;
```

Then import the schema (required for production):

```bash
mysql -u agromitra_app -p < database/schema.sql
# Optional sample data:
mysql -u agromitra_app -p < database/seed.sql
```

> **Tip:** If your local MySQL server already hosts another project in `agromitra_db`, point `DB_URL` to a dedicated database such as `agromitra_organic_db`.

---

## Local Development Setup

### 1. Configure Environment or Local Properties
Copy the example config file (ignored by Git):

```bash
cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
```

On Windows PowerShell:
```powershell
Copy-Item src\main\resources\application-local.properties.example src\main\resources\application-local.properties
```

Edit `src/main/resources/application-local.properties` and set:
- Your dedicated MySQL user & password.
- Initial `agromitra.admin.username` and `agromitra.admin.password` (required **only** when `admin_users` is empty; minimum 10 characters; must not match the username).

Alternatively, set environment variables:

| Variable | Required | Description |
| :--- | :--- | :--- |
| `DB_URL` (or `AGROMITRA_DB_URL`) | Prod: Yes | MySQL JDBC connection URL |
| `DB_USERNAME` (or `AGROMITRA_DB_USERNAME`) | Yes | Dedicated MySQL username |
| `DB_PASSWORD` (or `AGROMITRA_DB_PASSWORD`) | Yes | MySQL password |
| `ADMIN_USERNAME` | First run only | Initial admin username (never overwrites existing admin) |
| `ADMIN_PASSWORD` | First run only | Initial admin password (≥10 chars, stored as BCrypt hash) |
| `ADMIN_FULL_NAME` | No | Display name (default: `AgroMitra Administrator`) |
| `SERVER_PORT` | No | HTTP port (default: `8082`) |
| `COOKIE_SECURE` | No | Set `true` behind HTTPS (forced `true` in `prod` profile) |

### 2. Run Tests & Package
```bash
mvn clean test
mvn clean package
```

### 3. Start Locally
```bash
mvn spring-boot:run
```

Open:
- **Public site:** `http://localhost:8082/`
- **Admin Login:** `http://localhost:8082/admin-login.html`

After signing in, you can rotate your password anytime via **Change Password** in the Admin Dashboard header.

---

## Production Deployment Notes

Activate the production profile (`application-prod.properties`), which enforces:
- `spring.jpa.hibernate.ddl-auto=validate` (no automatic schema changes).
- No default credentials — startup fails fast if `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, or first-run `ADMIN_USERNAME`/`ADMIN_PASSWORD` are absent.
- `server.servlet.session.cookie.secure=true` and `same-site=strict`.
- Secure TLS JDBC connection recommended:
  ```text
  DB_URL=jdbc:mysql://db-host:3306/agromitra_db?sslMode=VERIFY_IDENTITY&serverTimezone=UTC
  ```
- Launch command:
  ```bash
  SPRING_PROFILES_ACTIVE=prod java -jar target/agromitra-1.0.0.jar
  ```

---

## API Documentation

Full endpoint details, request/response JSON examples, CSRF rules, and error formats are documented in [docs/API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md).

## License

Licensed under the [MIT License](LICENSE).
