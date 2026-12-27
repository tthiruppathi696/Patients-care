# Patient Registration and Management System

## Folder Overview

- `backend/` — Spring Boot (Java 17, Gradle) backend API
- `frontend/` — React + Tailwind CSS frontend (to be added in a later phase)
- `database/` — SQL schema and seed scripts (Phase 2)
- `postman/` — Postman API collection (to be added in a later phase)
- `docs/` — Project documentation (BRD, TRD, Implementation Plan)

## Prerequisites

- **JDK 17** (project builds and runs on Java 17)
- **XAMPP MySQL (MariaDB)** running locally on port `3306` with an empty database named `patient_db`

## Database Environment Variables

`backend/src/main/resources/application.properties` connects to `jdbc:mariadb://localhost:3306/patient_db` using:

- `DB_USERNAME` — database user (defaults to `root` if unset)
- `DB_PASSWORD` — database password (defaults to empty string if unset)

## How to Run the Backend

From the `backend/` directory:

- **macOS / Linux / Git Bash:**
  ```bash
  ./gradlew bootRun
  ```
- **Windows PowerShell / Command Prompt:**
  ```powershell
  .\gradlew.bat bootRun
  ```

## Health Check URL

Once running on port `8080`, verify the server is up at:

- `http://localhost:8080/api/health` -> returns `{"status":"UP"}`


## Database setup (Phase 2)

The database scripts are in the `database/` folder.

1. Start MySQL in XAMPP and open phpMyAdmin.
2. Create an empty database named `patient_db` (collation `utf8mb4_unicode_ci`).
3. Select `patient_db`, open the **Import** tab, and import `database/schema.sql`.
4. Import `database/seed.sql` the same way.

Both scripts are safe to run more than once.

### Tables (7)
`users`, `patients`, `doctors`, `appointments`, `medical_history`, `diagnoses`, `prescriptions`.

### Demo accounts (demo credentials only)
| Role | Username | Password |
|---|---|---|
| Admin | admin@gmail.com | admin123 |
| Receptionist | receptionist@gmail.com | receptionist123 |
| Doctor | doctor@gmail.com | doctor123 |

Passwords are stored as BCrypt hashes. The seed also creates one doctor profile
("Dr. Demo") linked to the doctor account. No patients or appointments are
seeded; register them through the API or the application.

### Connection settings
The backend connects to `jdbc:mariadb://localhost:3306/patient_db` as `root`
with an empty password. Override with the `DB_USERNAME` and `DB_PASSWORD`
environment variables. Hibernate does not create tables
(`spring.jpa.hibernate.ddl-auto=none`); the schema comes from `schema.sql`.