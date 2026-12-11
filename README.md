# UNILAK Student Hub – Backend API

REST API for managing students, built with **Spring Boot 4**, **Spring Data JPA**, **Bean Validation** and **MySQL**.

## Requirements
- JDK 25
- MySQL 8+ running on `localhost:3306`
- (Maven is not needed; use the included `mvnw` wrapper)

## Run
```bash
# Windows
mvnw.cmd spring-boot:run
# Linux / macOS
./mvnw spring-boot:run
```
The database `unilak_student_hub` and the `students` table are created automatically on first start.

Default DB login is `root` / `1234`. Change it without editing code by setting environment variables:

| Variable      | Meaning                    | Default |
|---------------|----------------------------|---------|
| `DB_URL`      | JDBC URL                   | local MySQL, database `unilak_student_hub` |
| `DB_USERNAME` | database user              | `root`  |
| `DB_PASSWORD` | database password          | `1234`  |

## Test
```bash
./mvnw test
```
Tests use an in-memory H2 database, so MySQL does not need to be running.

## Endpoints
| Method | URL | Description | Success |
|--------|-----|-------------|---------|
| GET | `/` | Welcome message | 200 |
| GET | `/api/health` | Health check | 200 |
| POST | `/api/students` | Create a student | 201 + `Location` header |
| GET | `/api/students` | List / search students (paginated) | 200 |
| GET | `/api/students/{id}` | Get one student | 200 |
| PUT | `/api/students/{id}` | Update a student | 200 |
| DELETE | `/api/students/{id}` | Delete a student | 204 |

### List parameters (all optional)
`q` (matches name, email or registration number), `faculty`, `page` (from 0), `size` (1–100, default 10),
`sortBy` (`id`, `fullName`, `email`, `registrationNumber`, `faculty`, `department`, `yearOfStudy`, `createdAt`),
`direction` (`asc` / `desc`).

### Student JSON
```json
{
  "fullName": "Alice Uwase",
  "email": "alice.uwase@example.com",
  "registrationNumber": "UNILAK-2023-001",
  "faculty": "Applied Sciences",
  "department": "Software Engineering",
  "yearOfStudy": 4
}
```
Rules: full name, email (valid format) and registration number are required; year of study is 1–6;
email and registration number must be unique.

### Errors
Every error has the same shape:
```json
{
  "timestamp": "2026-12-09T15:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/students",
  "fieldErrors": { "email": "Email must be a valid email address" }
}
```
Codes used: 400 (invalid input), 404 (student not found), 409 (duplicate email/registration number), 500 (unexpected).

## Project structure
```
src/main/java/com/unilak/student_hub
├── config/       WebConfig (CORS)
├── controller/   StudentController, HomeController, HealthController
├── dto/          StudentRequest, StudentResponse, PageResponse, ApiError
├── exception/    custom exceptions + GlobalExceptionHandler
├── model/        Student (JPA entity)
├── repository/   StudentRepository
└── service/      StudentService (business rules)
database/         schema.sql, sample-data.sql (optional)
requests.http     ready-made API requests
```
