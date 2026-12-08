# Academic ERP - Course Specialisation CRUD (Use Case 2.1)

Spring Boot REST API and React/Vite interface for managing course specialisations and browsing the courses registered under each specialisation.

## Deliverables

- `docs/project-report.pdf` - requirements, architecture, API, use-case/data/behavior diagrams, security, setup, and demo walkthrough.
- `docs/database-design.pdf` - conceptual and relational design, ORM mapping, constraints, and the complete SQL scripts.
- Runnable SQL files are under `database/`.

## Local setup

Requirements: Java 17+, Maven 3.8+, Node.js 20+, and MySQL 8.

1. Run `database/create_database.sql`. It creates a fresh schema and upgrades the earlier one-specialisation-per-course schema by copying existing course links into the join table.
2. Run `database/demo_data.sql` to load the sample specialisations, courses, and course links. It is safe to rerun.
3. Configure `DB_URL`, `DB_USER`, and `DB_PASSWORD` in your local environment. Set `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_NAME`, and `BOOTSTRAP_ADMIN_PASSWORD`; optionally set `BOOTSTRAP_USER_EMAIL`, `BOOTSTRAP_USER_NAME`, and `BOOTSTRAP_USER_PASSWORD` for a normal user. These values create missing account rows on startup; passwords are BCrypt-hashed and existing accounts are not overwritten. Set `GOOGLE_CLIENT_ID` for Google sign-in and optionally set `DEMO_AUTH_ENABLED` for local password sign-in.
4. From the project root, run `mvn spring-boot:run`.
5. From `frontend/`, run `npm install` and `npm run dev`. Set `VITE_GOOGLE_CLIENT_ID` in `.env.local` to enable Google login.

The API runs at `http://localhost:8080`; the frontend runs at `http://localhost:5173`. Vite proxies `/api` to Spring.

Set account passwords only in your local environment. Do not put them in source files, SQL scripts, or Git.

## Roles and behavior

- `ADMIN`: create, read, update, and delete specialisations; view their registered courses.
- `ADMIN`: add an existing course to a specialisation or remove its link. A course can belong to multiple specialisations; removing it never deletes the course.
- `USER`: browse specialisations and registered courses (read only).
- A specialisation cannot be deleted while course links exist; the API returns 409 Conflict.

Google sign-in verifies the account with Google, then loads its name and role from `app_users`. Password sign-in also loads the account from `app_users` and validates the password against its BCrypt hash. Keep `.env.local`, database credentials, bootstrap passwords, and OAuth configuration local; the root `.gitignore` excludes environment and secret configuration files.

The `database/` folder contains only the combined schema/upgrade script and the sample-data script. `create_database.sql` also creates `app_users` and performs the legacy course-link migration; there are no separate migration scripts to run.

## API

Protected requests use `Authorization: Bearer <token>`.

| Method | Route | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/demo` | Public when enabled | Verify a stored BCrypt password and sign in |
| POST | `/api/auth/google` | Public | Verify Google credential and sign in |
| GET | `/api/auth/me` | Signed in | Return current account |
| GET | `/api/specialisations` | ADMIN, USER | List specialisations with registered courses |
| GET | `/api/specialisations/{id}` | ADMIN, USER | Read one specialisation and its courses |
| POST | `/api/specialisations` | ADMIN | Create a specialisation |
| PUT | `/api/specialisations/{id}` | ADMIN | Update a specialisation |
| DELETE | `/api/specialisations/{id}` | ADMIN | Delete a specialisation with no registered courses |
| GET | `/api/specialisations/{id}/available-courses` | ADMIN, USER | List courses not linked to this specialisation |
| PUT | `/api/specialisations/{id}/courses/{courseId}` | ADMIN | Add a course link |
| DELETE | `/api/specialisations/{id}/courses/{courseId}` | ADMIN | Remove a course link without deleting the course |

## Feature change map

- HTTP routes: `src/main/java/edu/academic/timetable/controller/`
- CRUD, duplicate checks, role checks, and course associations: `service/SpecialisationService.java`
- Table definitions and repository queries: `entity/`, `repository/`, and `database/`
- Request validation and response models: `dto/`
- Google/demo identity and role mapping: `service/AuthService.java` and `application.properties`
- Browser API calls and auth state: `frontend/src/api/` and `frontend/src/auth/`
- Screens, forms, course listing, and responsive styles: `frontend/src/pages/`, `frontend/src/components/`, and `frontend/src/styles.css`
