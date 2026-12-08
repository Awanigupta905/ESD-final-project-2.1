# Academic ERP – Course Specialisation CRUD (Use Case 2.1)

**Student Name:** Awani Gupta  
**Roll Number:** MT2026016  
**GitHub Repository:** [ESD-final-project-2.1](https://github.com/Awanigupta905/ESD-final-project-2.1)

## Project Overview

Academic ERP is a web-based application developed using Spring Boot and React/Vite for managing academic course specialisations and browsing the courses registered under each specialisation.

The system provides role-based access for administrators and normal users, with authentication and course-association management.

## Technology Stack

- **Backend:** Java 17, Spring Boot, Spring Data JPA, Spring Security
- **Frontend:** React, Vite, JavaScript
- **Database:** MySQL 8.0.16+
- **Build Tool:** Maven
- **Authentication:** Google Sign-In and optional local password authentication

## Project Structure

```text
ESD-final-project-2.1/
│
├── database/
│   ├── create_database.sql
│   └── demo_data.sql
│
├── docs/
│   ├── project-report.pdf
│   └── database-design.pdf
│
├── frontend/
│
├── src/
│   └── main/
│
├── .gitignore
├── README.md
└── pom.xml
```

## Deliverables

- `docs/project-report.pdf` – Project requirements, architecture, API specification, use-case diagrams, database and behavior diagrams, security, setup instructions and demonstration walkthrough.
- `docs/database-design.pdf` – Conceptual and relational database design, ORM mapping, constraints and SQL scripts.
- `database/` – Database creation, schema upgrade and sample-data SQL scripts.

## Features

### 1. Authentication and Authorization

- Google Sign-In authentication.
- Optional local password-based demo authentication.
- Role-based access control using ADMIN and USER roles.
- Passwords are stored as BCrypt hashes.
- User roles are retrieved from the `app_users` table.

### 2. Specialisation Management

Administrators can:
- Create a specialisation.
- View all specialisations.
- Update specialisation details.
- Delete a specialisation when it has no registered course associations.

### 3. Course Association Management

Administrators can:
- View courses available for association.
- Add existing courses to a specialisation.
- Remove course associations.

A course can belong to multiple specialisations. Removing a course association does not delete the actual course record.

### 4. User Access

Normal users can:
- Browse specialisations.
- View registered courses.
- Access catalogue information in read-only mode.

### 5. Validation and Error Handling

- Duplicate specialisation codes are prevented.
- Invalid input is validated.
- Unauthorized operations are restricted.
- Deleting a specialisation with existing course links returns HTTP 409 Conflict.

## Database Design

The database contains four main tables:

1. `app_users` – Stores user account information and roles.
2. `specialisations` – Stores course specialisation details.
3. `courses` – Stores course information.
4. `specialisation_courses` – Junction table implementing the many-to-many relationship between specialisations and courses.

The junction table uses a composite primary key consisting of `specialisation_id` and `course_id`.

## Prerequisites

Install the following before running the application:

- Java 17 or later
- Maven 3.8 or later
- Node.js 20 or later
- MySQL 8.0.16 or later

## Local Setup and Installation

### Step 1: Clone the repository

```bash
git clone https://github.com/Awanigupta905/ESD-final-project-2.1.git
cd ESD-final-project-2.1
```

### Step 2: Set up the database

Run the database creation and schema upgrade script:

```bash
mysql -u root -p < database/create_database.sql
```

Load the sample data:

```bash
mysql -u root -p academic_erp_21 < database/demo_data.sql
```

The database creation script creates the required tables and migrates existing course associations from the earlier one-specialisation-per-course structure into the junction table.

The demo-data script can be safely rerun.

### Step 3: Configure environment variables

Configure the following variables in your local environment:

```bash
export DB_URL="jdbc:mysql://localhost:3306/academic_erp_21"
export DB_USER="root"
export DB_PASSWORD="your_database_password"

export BOOTSTRAP_ADMIN_EMAIL="admin@example.com"
export BOOTSTRAP_ADMIN_NAME="Admin"
export BOOTSTRAP_ADMIN_PASSWORD="your_admin_password"

export BOOTSTRAP_USER_EMAIL="user@example.com"
export BOOTSTRAP_USER_NAME="User"
export BOOTSTRAP_USER_PASSWORD="your_user_password"

export GOOGLE_CLIENT_ID="your_google_client_id"
export DEMO_AUTH_ENABLED=true
```

Use your own local credentials. Do not commit database passwords, bootstrap passwords, OAuth credentials or other secrets to GitHub.

Bootstrap account records are created when missing. Existing accounts are not overwritten. Passwords are BCrypt-hashed.

### Step 4: Run the Spring Boot backend

From the project root:

```bash
mvn spring-boot:run
```

The backend API runs at:

```text
http://localhost:8080
```

### Step 5: Run the React frontend

Open another terminal:

```bash
cd frontend
npm install
npm run dev
```

The frontend runs at:

```text
http://localhost:5173
```

Vite proxies `/api` requests to the Spring Boot backend.

For Google Sign-In, configure `VITE_GOOGLE_CLIENT_ID` in the frontend `.env.local` file.

## API Documentation

Protected API requests use:

```text
Authorization: Bearer <token>
```

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/demo` | Public when enabled | Local password sign-in |
| POST | `/api/auth/google` | Public | Google authentication |
| GET | `/api/auth/me` | Signed in | Get current account |
| GET | `/api/specialisations` | ADMIN, USER | List specialisations and registered courses |
| GET | `/api/specialisations/{id}` | ADMIN, USER | Get one specialisation |
| POST | `/api/specialisations` | ADMIN | Create a specialisation |
| PUT | `/api/specialisations/{id}` | ADMIN | Update a specialisation |
| DELETE | `/api/specialisations/{id}` | ADMIN | Delete a specialisation without registered courses |
| GET | `/api/specialisations/{id}/available-courses` | ADMIN, USER | List available courses |
| PUT | `/api/specialisations/{id}/courses/{courseId}` | ADMIN | Add a course association |
| DELETE | `/api/specialisations/{id}/courses/{courseId}` | ADMIN | Remove a course association |

## Roles and Permissions

| Feature | ADMIN | USER |
|---|---|---|
| View specialisations | Yes | Yes |
| View registered courses | Yes | Yes |
| Create specialisations | Yes | No |
| Update specialisations | Yes | No |
| Delete specialisations | Yes | No |
| Add course associations | Yes | No |
| Remove course associations | Yes | No |

## Important Error Responses

| HTTP Status | Description |
|---|---|
| 400 | Invalid request or validation error |
| 401 | Authentication required or invalid credentials |
| 403 | Access denied |
| 404 | Requested resource not found |
| 409 | Duplicate data or deletion blocked by existing course links |

## Security Notes

- Never commit `.env.local` files or database credentials.
- Keep bootstrap passwords and Google OAuth configuration in local environment variables.
- Passwords are stored using BCrypt hashing.
- Protected endpoints require authentication and appropriate role permissions.
- The repository's `.gitignore` excludes environment and secret configuration files.

## Feature Change Map

- **HTTP routes:** `src/main/java/edu/academic/timetable/controller/`
- **Business logic and course associations:** `service/SpecialisationService.java`
- **Authentication and role mapping:** `service/AuthService.java`
- **Database entities:** `entity/`
- **Database repositories:** `repository/`
- **Request validation and response models:** `dto/`
- **Frontend API calls:** `frontend/src/api/`
- **Frontend authentication:** `frontend/src/auth/`
- **Frontend pages and components:** `frontend/src/pages/` and `frontend/src/components/`

## Repository

GitHub: [https://github.com/Awanigupta905/ESD-final-project-2.1](https://github.com/Awanigupta905/ESD-final-project-2.1)

---

**Academic ERP – Course Specialisation CRUD (Use Case 2.1)**  
**Developed by:** Awani Gupta  
**Roll Number:** MT2026016