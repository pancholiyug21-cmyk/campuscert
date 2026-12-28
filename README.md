# 🎓 CampusCert

**Campus events, verified.** A full-stack web app where college clubs run events, take attendance by QR code, and issue PDF certificates that anyone can verify in seconds.

🔗 **Live demo:** https://d3jxcqllud124v.cloudfront.net

![Home page](docs/screenshots/home.png)

---

## ✨ Features

### For students
- Sign up, browse upcoming events, search and filter by category
- Register in one click and get a **personal QR pass**
- Download **PDF certificates** for attended events

### For club coordinators
- Request a club (approved by an admin)
- Create, edit, publish and unpublish events with seat limits
- **Scan QR passes with a phone camera** at the door: live attendance counter
- Issue certificates to everyone who attended, in one click

### For admins
- Approve or reject club requests, manage users and roles
- **Dashboard** with charts: registrations over time, attendance per event, verification results
- Revoke a certificate (with a reason) if it was issued by mistake

### For anyone (recruiters, employers)
- **Verify a certificate** by scanning its QR code or entering its code
- Shows **Genuine**, **Revoked** or **Not found**, and every check is logged

---

## 🛠 Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 25, Spring Boot 4, Spring MVC, Spring Data JPA (Hibernate) |
| Security | Spring Security: BCrypt passwords, form login, roles, CSRF protection, method security (`@PreAuthorize`) |
| Database | PostgreSQL 18, **Flyway** migrations (V1–V10) |
| Frontend | Thymeleaf, HTML, CSS (responsive, mobile menu), JavaScript |
| QR & PDF | ZXing (QR generation), html5-qrcode (camera scanning), OpenPDF (certificates) |
| Charts | Chart.js |
| Cloud | AWS Elastic Beanstalk (EC2), Amazon RDS, Amazon CloudFront (HTTPS) |

---

## 🏗 Architecture

```mermaid
flowchart LR
    U[Phone / Laptop] -- HTTPS --> CF[Amazon CloudFront<br/>free TLS certificate]
    CF -- HTTP --> EB[Elastic Beanstalk<br/>EC2 · Spring Boot]
    EB -- "port 5432<br/>(security-group rule)" --> DB[(Amazon RDS<br/>PostgreSQL · private)]
```

- The database has **no public access**; only the app's security group may connect.
- Secrets (database password and so on) are **environment variables**, never in the code or on GitHub.
- CloudFront terminates HTTPS; a small filter (`PublicUrlFilter`) tells the app its public address so redirects and QR links stay on HTTPS.

### Request flow: from registration to verified certificate
```mermaid
sequenceDiagram
    participant S as Student
    participant C as Coordinator
    participant A as CampusCert
    participant R as Recruiter
    S->>A: Register for event
    A-->>S: QR pass (unique token)
    C->>A: Scan pass at the door
    A-->>C: ✅ Attendance recorded
    C->>A: Issue certificates
    A-->>S: PDF certificate with verification QR
    R->>A: Scan certificate QR
    A-->>R: Genuine ✅ / Revoked ⚠️ / Not found ❌
```

---

## 🗃 Database design

```mermaid
erDiagram
    APP_USER ||--o{ CLUB : coordinates
    CLUB ||--o{ EVENT : runs
    EVENT ||--o{ REGISTRATION : has
    APP_USER ||--o{ REGISTRATION : makes
    REGISTRATION ||--o| ATTENDANCE : "checked in"
    REGISTRATION ||--o| CERTIFICATE : earns
    CERTIFICATE ||--o{ VERIFICATION_LOG : "verified by"
```

Design decisions worth noting:
- **Unique constraints** stop double registration (`event_id, user_id`) and double check-in.
- **Pessimistic locking** (`SELECT … FOR UPDATE`) prevents overbooking when many students register at once.
- Certificates store **snapshots** (name, event, club, date), so a certificate stays correct even if the event is edited later.
- `JOIN FETCH` queries avoid the N+1 problem on list pages.
- Every schema change is a versioned **Flyway migration**; Hibernate only validates (`ddl-auto=validate`).

---

## 🔐 Security highlights
- Passwords hashed with **BCrypt**
- **CSRF tokens** on every form
- Role checks in two layers: URL rules in `SecurityConfig` **and** `@PreAuthorize` in services
- **Object-level permissions**: a coordinator can only manage their own club's events
- **Rate limiting** on the public verify page (20 requests/minute per IP → HTTP 429)
- Secure, HttpOnly, SameSite session cookies in production; no stack traces shown to users
- Custom error pages (403, 404, 429, 5xx)

---

## 📸 Screenshots

| Events | QR pass | Scanner |
|---|---|---|
| ![Events](docs/screenshots/events.png) | ![QR pass](docs/screenshots/qr-pass.png) | ![Scanner](docs/screenshots/scanner.png) |

| Certificate (PDF) | Verification | Admin dashboard |
|---|---|---|
| ![Certificate](docs/screenshots/certificate.png) | ![Verify](docs/screenshots/verify.png) | ![Dashboard](docs/screenshots/dashboard.png) |

---

## 🚀 Run it locally

**Requirements:** Java 25, PostgreSQL 18, Maven (or the included Maven wrapper)

1. Create a database:
   ```sql
   CREATE DATABASE campuscert;
   ```
2. In the project root (next to `pom.xml`), create `application-local.properties` (it is git-ignored):
   ```properties
   spring.datasource.password=YOUR_LOCAL_POSTGRES_PASSWORD
   ```
3. Start the app:
   ```bash
   ./mvnw spring-boot:run
   ```
   Flyway creates all tables automatically.
4. Open http://localhost:8080 and sign up.

### Production settings (environment variables)
| Variable | Purpose |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_URL` | `jdbc:postgresql://<host>:5432/campuscert?sslmode=require` |
| `DB_USERNAME` / `DB_PASSWORD` | database credentials |
| `APP_BASE_URL` | public HTTPS address (used in QR codes and redirects) |
| `ADMIN_EMAIL` | promotes this existing user to admin at startup |

---

## 📁 Project structure
```
src/main/java/com/campuscert/campuscert
├── config/        Security, filters (rate limit, public URL), admin bootstrap
├── controller/    Web pages and the scanner JSON API
├── dto/           Form objects with validation
├── model/         JPA entities
├── repository/    Spring Data repositories and custom queries
└── service/       Business logic (registration, attendance, certificates, verification)
src/main/resources
├── db/migration/  Flyway migrations V1–V10
├── templates/     Thymeleaf pages and shared layout
└── static/        CSS and JavaScript (scanner, mobile menu)
```

---

## 👤 Author
**Yug Pancholi**

Built step by step as a college project, from an empty folder to a secure deployment on AWS.
