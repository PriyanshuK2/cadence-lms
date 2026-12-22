# Cadence LMS — Full-Stack Learning Management System

A production-structured Learning Management System built with **Java 21 + Spring Boot 3.3.5**, **Spring Security 6 + JWT (jjwt 0.12.6)**, **MySQL 8.0**, and **React 18 (Vite + React Router + Vanilla CSS)**.

## Features

- **JWT Spring Security Authentication & RBAC**
  - Stateless `SecurityFilterChain` (`SessionCreationPolicy.STATELESS`)
  - BCrypt password hashing + HMAC-SHA256 signed JWT tokens
  - Roles: `STUDENT`, `INSTRUCTOR`, `ADMIN` (public registration cannot self-assign `ADMIN`)
  - Custom JSON `401 Unauthorized` & `403 Forbidden` handlers
  - Method-level protection (`@PreAuthorize`) + resource ownership checks
- **Home Screen & Catalog**
  - Editorial landing home screen with signed-in **Continue Learning** strip
  - Searchable, filterable course catalog (category, level, keyword)
  - Course detail pages with curriculum outline, outcomes, instructor bio, assessments, and live Q&A
- **Learning Screen (`/learn/:courseId`)**
  - Curriculum sidebar with real-time completion percentages
  - Article, video walkthrough preview, and copyable code lab blocks
  - Mark lesson complete/incomplete persisted to MySQL
  - Personal private study notes per lesson
  - Lesson bookmarking & course Q&A discussions
  - Previous/Next lesson flow leading directly into attached tests
- **Tests / Assessments Screen (`/tests` & `/quizzes/:quizId`)**
  - Timed assessment countdown with urgent indicator and auto-submit
  - Numbered question navigator strip + Flag-for-Review markers
  - Strict server-side grading — correct answers and explanations are **never** leaked before submission
  - Visual score ring, pass/fail threshold check, full per-question breakdown, and attempt history
- **More Features**
  - **Certificates**: Automatic unlock at 100% completion + passing quiz, printable diploma modal, and public verification endpoint (`CAD-MYSQL26` seeded sample)
  - **Learner Dashboard (`/dashboard`)**: KPIs, enrolled courses, saved bookmarks, recent test scores, earned certificates
  - **Profile Settings (`/profile`)**: Edit full name, headline, and bio
  - **Instructor Studio (`/instructor`)**: Create courses with cover art, toggle publish/draft status, track enrollment counts
  - **Admin Console (`/admin`)**: Platform analytics and live user role assignment (`STUDENT` / `INSTRUCTOR` / `ADMIN`)

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| **Student** | `student@cadence.lms` | `Student123!` |
| **Instructor** | `instructor@cadence.lms` | `Instructor123!` |
| **Admin** | `admin@cadence.lms` | `Admin123!` |

*(You can also click the quick-fill demo buttons directly on the `/login` screen.)*

## Architecture

```
lms/
├── docker-compose.yml       # MySQL 8.0 container (cadence_lms DB)
├── backend/                 # Spring Boot 3.3.5 + Security JWT + JPA + MySQL
│   ├── src/main/java/com/cadence/lms/
│   │   ├── config/          # SecurityConfig, DataSeeder
│   │   ├── security/        # JwtService, JwtAuthenticationFilter, UserDetails, 401/403 handlers
│   │   ├── entity/          # 14 JPA entities (User, Course, Module, Lesson, Quiz, Attempt, Note, Bookmark, Certificate, etc.)
│   │   ├── repository/      # Spring Data JPA repositories
│   │   ├── dto/             # Typed Java record request/response DTOs
│   │   ├── service/         # Domain services
│   │   ├── controller/      # REST API controllers
│   │   └── exception/       # GlobalExceptionHandler
│   └── src/test/            # MockMvc integration tests (auth, RBAC, quiz non-leakage, privilege escalation)
└── frontend/                # React 18 + Vite + React Router + Vanilla CSS
    ├── public/images/       # Bespoke editorial course & hero artwork
    └── src/                 # API client, Auth/Toast contexts, components, and 12 screens
```

## Quick Start

### 1. Start MySQL 8.0
```bash
cd lms
docker compose up -d
```

### 2. Run Spring Boot Backend (port `8080`)
```bash
cd backend
mvn spring-boot:run
```
> Optional H2 fallback (no MySQL required): `mvn spring-boot:run -Dspring-boot.run.profiles=h2`

### 3. Run Automated Backend Integration Tests
```bash
cd backend
mvn test
```

### 4. Run React Frontend (port `5173`)
```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` requests cleanly to `http://127.0.0.1:8080`.

## Key API Endpoints

| Method | Path | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register `STUDENT` or `INSTRUCTOR`, returns JWT |
| `POST` | `/api/auth/login` | Public | Authenticate & issue JWT Bearer token |
| `GET` | `/api/auth/me` | Auth | Current authenticated user profile |
| `GET` | `/api/courses` | Public | Search/filter published courses |
| `GET` | `/api/courses/{id}` | Public | Full syllabus, instructor, quizzes |
| `POST` | `/api/courses/{id}/enroll` | Auth | Enroll in a course (idempotent) |
| `GET` | `/api/learning/dashboard` | Auth | Learner stats, courses, bookmarks, scores, certificates |
| `GET` | `/api/learning/courses/{id}` | Auth | Learning workspace payload |
| `PUT` | `/api/learning/lessons/{id}/progress` | Auth | Toggle lesson completion & recalculate % |
| `PUT` | `/api/learning/lessons/{id}/note` | Auth | Save private study note |
| `POST` | `/api/learning/lessons/{id}/bookmark` | Auth | Toggle lesson bookmark |
| `GET` | `/api/quizzes/{id}` | Auth | Fetch quiz questions (answers stripped) |
| `POST` | `/api/quizzes/{id}/submit` | Auth | Grade attempt server-side & auto-issue certificate if eligible |
| `GET` | `/api/certificates/verify/{code}` | Public | Verify authenticity of a certificate code |
| `POST` | `/api/instructor/courses` | Instructor/Admin | Create a new course |
| `GET` | `/api/admin/overview` | Admin | Platform KPIs & all courses |
| `PATCH` | `/api/admin/users/{id}/role` | Admin | Update a user's RBAC role |

## Deploying to Vercel (Frontend) & Render (Backend)

### Backend on Render (Docker)
This repo includes `backend/Dockerfile` and `render.yaml`.
1. Push this repo to GitHub (`https://github.com/PriyanshuK2/cadence-lms`).
2. In **Render Dashboard** → **New** → **Blueprint** (or **Web Service** pointing to `rootDir: backend`, runtime: **Docker**).
3. **Database choice**:
   - **External MySQL 8.0** (recommended for persistence — e.g., Aiven, TiDB Cloud, or Railway): set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` env vars and remove `SPRING_PROFILES_ACTIVE=h2`.
   - **Quick demo mode**: keep `SPRING_PROFILES_ACTIVE=h2` (uses MySQL-compatible in-memory H2; resets on redeploy/sleep).
4. Set `CORS_ALLOWED_ORIGINS` to your Vercel domain (e.g., `https://cadence-lms.vercel.app,https://*.vercel.app`).
5. Copy the live backend URL (e.g., `https://cadence-lms-backend.onrender.com`).

### Frontend on Vercel (React + Vite)
This repo includes `frontend/vercel.json` for SPA client-side routing.
1. In **Vercel Dashboard** → **Add New Project** → import the same GitHub repo.
2. Set **Root Directory** to `frontend` (Framework Preset: **Vite**).
3. Add Environment Variable:
   - `VITE_API_BASE_URL` = `https://<your-render-service>.onrender.com/api`
4. Click **Deploy**.
