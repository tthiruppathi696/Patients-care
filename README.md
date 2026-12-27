# PatientCare - Patient Registration and Management System

Student project with three roles: Admin, Receptionist and Doctor.

## Features
| Role | Features |
|---|---|
| Admin | Dashboard, doctors, receptionists, patients, appointments, medical history and prescriptions (view) |
| Receptionist | Dashboard, register and edit patients, book, check in and cancel appointments |
| Doctor | Own dashboard, patients and appointments, diagnosis, prescriptions, medical history |
| All | Login, change password, patient PDF report |

## Tech stack
- Backend: Spring Boot, Gradle, JDK 17, JWT, MySQL/MariaDB (XAMPP)
- Frontend: React, Vite, Tailwind CSS v4, React Router, Axios, Lucide, Recharts

## Run locally
1. Start MySQL in XAMPP. Check the database settings in the backend's `application.properties`.
2. Backend (port 8080): `cd backend` then `.\gradlew bootRun`
3. Frontend: `cd frontend`, `npm install`, `npm run dev`, then open the URL Vite prints.

In development, Vite forwards `/api` to `http://localhost:8080`.

## Build and check
`npm run build` and `npm run lint` (in `frontend`).

## Known limitations
- No screen for patient deactivate/reactivate or the disease filter.
- Saved prescription medicines cannot be edited or deleted.
- Production hosting and CORS are not configured.
- The frontend bundle is over 500 kB (build warning only).

