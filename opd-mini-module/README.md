# OPD Mini-Module (Spring Boot + JPA + MySQL + Angular)

A compact, demo-ready Outpatient Department (OPD) mini-module covering **Patient Registration**, **Appointment Booking**, and **Doctor Consultation Summary**.

## Tech Stack
- **Backend:** Java 21+, Spring Boot 4.2, Spring Data JPA (Hibernate), Spring WebMVC, Bean Validation
- **Database:** MySQL 8 (`opd_db`)
- **Frontend:** Angular 19 (Standalone components, Angular Router, HttpClient, Template-driven forms with accessible validation)

---

## Project Structure

```
opd-mini-module/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/opd/mini/
│       ├── config/WebConfig.java                 # CORS for http://localhost:4200
│       ├── controller/                           # REST API endpoints (/api/patients, /api/appointments, /api/consultations)
│       ├── dto/                                  # Request & Response Java records with Jakarta Validation
│       ├── entity/                               # JPA entities (Patient, Appointment, Consultation)
│       ├── exception/                            # GlobalExceptionHandler, 404/409/400 JSON error formatting
│       ├── repository/                           # Spring Data JPA repositories
│       └── service/                              # Transactional business logic
└── frontend/
    └── src/app/
        ├── components/
        │   ├── patients/                         # Screen 1: Patient Register / List + Search
        │   ├── appointments/                     # Screen 2: Appointment Book / Today's List
        │   └── consultation/                     # Screen 3: Doctor Consultation Form + Patient History
        ├── models/opd.models.ts                  # TypeScript interfaces
        └── services/opd-api.service.ts           # Angular HttpClient wrapper
```

---

## Functional & Code Flow (For Review)

1. **Patient Registration (`/patients`)**
   - **UI:** `PatientsComponent` submits `PatientRequest` (name, gender, age, phone) to `POST /api/patients` and loads/searches records via `GET /api/patients?search=...`.
   - **Backend:** `PatientController` -> `PatientService` -> `PatientRepository` (`findAllByOrderByIdDesc` or `findByNameContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc`) -> MySQL `patients` table.

2. **Appointment Booking (`/appointments`)**
   - **UI:** `AppointmentsComponent` loads patients into a `<select>`, submits `AppointmentRequest` (patientId, doctorName, appointmentTime) to `POST /api/appointments`, and displays today's visits via `GET /api/appointments/today` (with an optional toggle for all appointments).
   - **Backend:** `AppointmentController` -> `AppointmentService` resolves `Patient` by ID, saves `Appointment` with `status = SCHEDULED` -> MySQL `appointments` table (`ManyToOne` to `patients`).

3. **Consultation Summary (`/consultation`)**
   - **UI:** `ConsultationComponent` lets the doctor pick a `SCHEDULED` appointment (or arrive directly via the `Consult` button on Screen 2), enter 2 vitals (`bloodPressure`, `temperature`) + `notes`, and submit `POST /api/consultations`. The right panel shows completed consultations for any selected patient via `GET /api/consultations/patient/{patientId}`.
   - **Backend:** `ConsultationController` -> `ConsultationService.completeConsultation` runs inside `@Transactional`, verifies the appointment isn't already completed (returns `409 Conflict` if duplicate), updates `Appointment.status = COMPLETED`, and persists `Consultation` (`OneToOne` to `appointments`).

---

## How to Run Locally

### 1. Database (MySQL 8)
Update MySQL credentials if your `root` password differs from `root` (either set `MYSQL_USER` / `MYSQL_PASSWORD` environment variables or edit `backend/src/main/resources/application.properties`):
- URL: `jdbc:mysql://localhost:3306/opd_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata`

### 2. Start Backend (port 8080)
```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-24"
$env:Path = "C:\Program Files\Java\jdk-24\bin;$env:Path"
$env:MYSQL_PASSWORD = "your_mysql_password"
.\mvnw.cmd spring-boot:run
```

### 3. Start Angular Frontend (port 4200)
```powershell
cd frontend
npm start
```
Open `http://localhost:4200`.
