# BackToYou
## Smart Lost & Found Management System

A full-stack, database-driven **Smart Lost & Found Management System** built with **Spring Boot (Java 17)**, **React.js (Vite + Tailwind CSS)**, **MySQL**, and **JWT Role-Based Access Control**.

---

## Architecture & Project Structure

The backend and frontend are built as two separate projects:

```text
LostFoundAPP/
├── backend/                          # Spring Boot 3.5.7 + Java 17 REST API
│   ├── database/
│   │   ├── schema.sql                # MySQL relational schema & indexes
│   │   └── seed.sql                  # Reference seed SQL
│   ├── src/main/java/com/smartlostfound/
│   │   ├── config/                   # DataSeeder
│   │   ├── controller/               # REST Controllers (Auth, Items, Files, Claims, Recovery, Notifications, Dashboard, Moderator, Admin)
│   │   ├── dto/                      # Request & Response DTOs
│   │   ├── entity/                   # JPA Entities (User, Item, Claim, Notification, Recovery, AuditLog) & Enums
│   │   ├── exception/                # GlobalExceptionHandler & custom HTTP exceptions
│   │   ├── repository/               # Spring Data JPA repositories
│   │   ├── security/                 # JwtTokenProvider, JwtAuthenticationFilter, SecurityConfig, SecurityUtils
│   │   ├── service/                  # Transactional business logic & FileStorageService
│   │   └── util/                     # ReferenceIdGenerator
│   ├── src/main/resources/
│   │   └── application.properties    # MySQL, JPA, Multipart, JWT, CORS, and Mail configuration
│   └── src/test/                     # JUnit 5, Mockito & Spring Boot MockMvc integration tests
└── frontend/                         # React 18 + Vite + Tailwind CSS SPA
    ├── src/
    │   ├── api/                      # Axios client with JWT interceptor & API modules
    │   ├── components/               # Layout, ProtectedRoute, ItemCard, ItemForm, StatusBadge, Pagination, ConfirmDialog
    │   ├── context/                  # AuthContext, ToastContext
    │   ├── pages/                    # All 20+ application pages (Public, User, Moderator, Admin)
    │   └── utils/                    # Shared constants
    └── vite.config.js                # Vite dev server & /api proxy to localhost:8080
```

---

## Prerequisites

- **Java 17+**
- **Maven 3.9+** (or the Maven wrapper distribution)
- **Node.js 20+** and **npm 10+**
- **MySQL 8.0+**

---

## Database Setup (MySQL)

1. Ensure your local MySQL server is running on port `3306`.
2. Either run the SQL schema manually:
   ```sql
   SOURCE backend/database/schema.sql;
   ```
   Or let Spring Boot auto-create the `smart_lost_found` database and tables on startup (`createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`).
3. Configure your MySQL credentials in `backend/src/main/resources/application.properties` or via environment variables:
   - `DB_URL` (default: `jdbc:mysql://localhost:3306/smart_lost_found?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
   - `DB_USERNAME` (default: `root`)
   - `DB_PASSWORD` (default: `root`)
   - `JWT_SECRET` (override in production with a strong 64+ character secret)

---

## Running the Application Locally

### 1. Start the Backend (Port 8080)

```powershell
cd backend
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

On the first startup against an empty database (with `app.seed.enabled=true`), `DataSeeder` automatically creates realistic development accounts, lost/found reports, claims, recovery records, notifications, and audit logs.

#### Development Seed Accounts
All seed accounts use the password **`Password@123`**:
- **Administrator:** `admin@smartlostfound.edu`
- **Moderator:** `moderator@smartlostfound.edu`
- **Student / User 1:** `student@smartlostfound.edu`
- **Student / User 2:** `maya@smartlostfound.edu`

### 2. Start the Frontend (Port 5173)

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser. Vite proxies `/api/*` requests directly to `http://localhost:8080`.

---

## Running Tests

### Backend Unit & Integration Tests (JUnit 5 + Mockito + Spring Boot Test + H2)

```powershell
cd backend
mvn test
```

Test coverage includes:
- User registration & login with BCrypt + JWT
- Role-based authorization (`401` unauthenticated, `403` non-admin on `/api/admin/**`)
- Lost-item & found-item reporting with unique reference IDs and hidden `sensitiveDetails`
- Advanced multi-criteria search & pagination
- Image upload validation (JPG, JPEG, PNG, WEBP, max 5MB, invalid MIME/extension rejection)
- Ownership claim submission, duplicate claim prevention, self-approval blocking, admin approval & rejection
- Handover verification & owner collection confirmation
- Unauthorized item modification protection

### Frontend Production Build Verification

```powershell
cd frontend
npm run build
```

---

## Key REST API Endpoints

| Module | Method & Path | Access |
|---|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/forgot-password`, `POST /api/auth/reset-password` | Public |
| Profile | `GET /api/auth/me`, `PUT /api/auth/profile`, `PUT /api/auth/change-password` | Authenticated |
| Items | `POST /api/items/lost`, `POST /api/items/found`, `PUT /api/items/{id}`, `DELETE /api/items/{id}`, `GET /api/items/my-reports` | Authenticated |
| Browse & Search | `GET /api/items`, `GET /api/items/search`, `GET /api/items/{id}`, `GET /api/items/reference/{refId}` | Public |
| Files | `POST /api/files/upload`, `GET /api/files/{filename}` | Upload: Auth, Get: Public |
| Claims | `POST /api/claims`, `GET /api/claims/my-claims` | Authenticated |
| Recovery | `POST /api/recovery/{itemId}/confirm`, `GET /api/recovery/my-recoveries` | Authenticated |
| Notifications | `GET /api/notifications`, `PUT /api/notifications/{id}/read`, `PUT /api/notifications/read-all` | Authenticated |
| Moderator | `GET /api/moderator/items`, `PUT /api/moderator/items/{id}/verify`, `PUT /api/moderator/items/{id}/flag`, `DELETE /api/moderator/items/{id}/image`, `PUT /api/moderator/claims/{id}/forward` | `MODERATOR`, `ADMIN` |
| Admin | `GET /api/admin/dashboard`, `GET /api/admin/users`, `GET /api/admin/items`, `GET /api/admin/claims`, `PUT /api/admin/claims/{id}/approve`, `PUT /api/admin/claims/{id}/reject`, `POST /api/admin/recoveries/{itemId}/handover`, `GET /api/admin/analytics`, `GET /api/admin/audit-logs` | `ADMIN` only |

---

## API Testing Example (cURL / Postman)

1. **Login to obtain JWT:**
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"student@smartlostfound.edu","password":"Password@123"}'
   ```
2. **Report a Lost Item:**
   ```bash
   curl -X POST http://localhost:8080/api/items/lost \
     -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
     -H "Content-Type: application/json" \
     -d '{"itemName":"iPad Air","category":"Electronics","description":"Blue iPad Air left in Study Hall 2","location":"Library Study Hall 2","eventDate":"2026-12-10","color":"Blue","brand":"Apple","sensitiveDetails":"Engraved A.S. on back"}'
   ```
3. **Search Found Items:**
   ```bash
   curl "http://localhost:8080/api/items/search?itemType=FOUND&category=Electronics&page=0&size=10"
   ```
