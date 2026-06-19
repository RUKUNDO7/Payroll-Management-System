# Enterprise Payroll Management System

Government of Rwanda ERP — Employee Management and Payroll Management backend.

## Tech Stack

- Java 21
- Spring Boot 3.4
- Spring Data JPA
- Spring Security (JWT Bearer tokens)
- PostgreSQL
- Flyway (schema + DB routines)
- Swagger UI

## Database Design (ERD)

```mermaid
erDiagram
    EMPLOYEES ||--|| EMPLOYMENTS : has
    EMPLOYEES ||--o{ PAYSLIPS : receives
    EMPLOYEES ||--o{ PAYROLL_MESSAGES : notified
    EMPLOYEES ||--o| USERS : linked_to
    EMPLOYMENTS ||--o{ PAYSLIPS : generates
    PAYROLL_RUNS ||--o{ PAYROLL_ENTRIES : contains
    PAYROLL_RUNS ||--o{ PAYSLIPS : approves_into
    PAYROLL_ENTRIES }o--|| EMPLOYEES : for
    PAYROLL_ENTRIES }o--|| EMPLOYMENTS : based_on
    PAYSLIPS ||--o| PAYROLL_MESSAGES : triggers

    EMPLOYEES {
        bigint id PK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar district
        varchar mobile
        date date_of_birth
    }

    EMPLOYMENTS {
        bigint id PK
        bigint employee_id FK UK
        varchar employee_code UK
        varchar department
        varchar position
        numeric salary
        varchar status
        date joining_date
    }

    DEDUCTIONS {
        bigint id PK
        varchar name UK
        numeric percentage
        varchar category
        boolean active
    }

    PAYROLL_RUNS {
        bigint id PK
        int month
        int year UK
        varchar status
    }

    PAYROLL_ENTRIES {
        bigint id PK
        bigint payroll_run_id FK
        bigint employee_id FK
        numeric base_salary
        numeric net_salary
        int month
        int year UK
    }

    PAYSLIPS {
        bigint id PK
        bigint employee_id FK
        varchar employee_code
        numeric base_salary
        numeric gross
        numeric net_salary
        varchar status
        int month
        int year UK
    }

    PAYROLL_MESSAGES {
        bigint id PK
        bigint employee_id FK
        bigint payslip_id FK UK
        text message
        int month
        int year
    }

    USERS {
        bigint id PK
        varchar username UK
        varchar password
        varchar role
        bigint employee_id FK
    }
```

## Spring Boot Flow Diagram

```mermaid
flowchart TD
    A[Admin / Employee Client] -->|POST /api/auth/login| B[AuthService]
    B -->|JWT| A
    A -->|Bearer Token| C[Spring Security + JWT Filter]
    B --> C[REST Controllers]
    C --> D[Service Layer]
    D --> E[Spring Data JPA Repositories]
    E --> F[(PostgreSQL)]

    subgraph Employee Management
        C1[EmployeeController] --> D1[EmployeeService]
        D1 --> E1[EmployeeRepository / EmploymentRepository]
    end

    subgraph Deductions Management
        C2[DeductionController] --> D2[DeductionService]
        D2 --> E2[DeductionRepository]
    end

    subgraph Payroll Processing
        C3[PayrollController] --> D3[PayrollService]
        D3 --> D4[PayrollCalculator]
        D3 -->|Generate| E3[PayrollRun + PayrollEntry]
        D3 -->|Approve| G[approve_payroll PROCEDURE]
        G -->|CURSOR loop| H[INSERT payslips]
        H --> I[TRIGGER: notify_employee_on_payslip_insert]
        I --> J[INSERT payroll_messages]
        I --> K[UPDATE payslip status = PAID]
    end

    subgraph Payslip Viewing
        C4[PayslipController] --> D3
        C5[PayrollMessageController] --> D5[PayrollMessageService]
    end
```

## Payroll Formulas

For base salary `B`:

| Component | Formula |
|-----------|---------|
| House | round(B × 14%, 1,000 RWF) |
| Transport | round(B × 14%, 1,000 RWF) |
| Gross | B + House + Transport |
| EmployeeTax | B × 30% |
| Pension | B × 6% |
| MedicalInsurance | B × 5% |
| Others | B × 4% |
| Net Salary | Gross − (Tax + Pension + Medical + Others) − (B × 1%) |

**Example (Peter, B = 70,000 RWF):**

- House = 10,000 | Transport = 10,000 | Gross = 90,000
- Deductions = 21,000 + 4,200 + 3,500 + 2,800 = 31,500
- Base levy = 700
- Net = 90,000 − 31,500 − 700 = **57,800 RWF**

## Setup

### 1. PostgreSQL

```sql
CREATE DATABASE rwanda_payroll;
```

Update `application.properties` with your DB credentials.

### 2. Run Application

```bash
./mvnw spring-boot:run
```

Flyway creates tables, seed data loads on startup, and DB routines are installed automatically.

### 3. Swagger UI

http://localhost:8080/swagger-ui.html

## Authentication (JWT)

### Login

`POST /api/auth/login` (no auth required)

```json
{
  "username": "admin",
  "password": "admin123"
}
```

Response:

```json
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "admin",
  "role": "ADMIN",
  "employeeId": null
}
```

### Using the token

Send on every protected request:

```
Authorization: Bearer <accessToken>
```

In Swagger UI: click **Authorize**, enter `Bearer <token>` (or just the token if prompted for bearer).

Token expiry is configured in `application.properties` (`jwt.expiration-ms`, default 1 hour).

## Seeded Users

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| peter.mugisha@gov.rw | employee123 | EMPLOYEE |
| alice.uwase@gov.rw | employee123 | EMPLOYEE |

## API Endpoints

### Employees (`ADMIN` for write)
- `POST /api/employees` — Create employee
- `GET /api/employees` — List all
- `GET /api/employees/{id}` — Get by ID
- `PUT /api/employees/{id}` — Update
- `DELETE /api/employees/{id}` — Delete

### Deductions (`ADMIN` for write)
- `POST /api/deductions`
- `GET /api/deductions`
- `GET /api/deductions/{id}`
- `PUT /api/deductions/{id}`
- `DELETE /api/deductions/{id}`

### Payroll (`ADMIN`)
- `POST /api/payroll/generate` — Body: `{ "month": 6, "year": 2026 }`
- `POST /api/payroll/{payrollRunId}/approve` — Triggers DB procedure + messaging
- `GET /api/payroll/runs` — Paginated list (default: `page=0&size=12&sort=year,desc`)
- `GET /api/payroll/runs/{id}`
- `GET /api/payroll/runs/period?month=6&year=2026`
- `GET /api/payroll/runs/{id}/download?format=csv` — CSV file download (ADMIN)

### Payslips
- `GET /api/payslips/{id}`
- `GET /api/payslips/employee/{employeeId}` — Paginated (default: `sort=year,desc`)
- `GET /api/payslips/employee/{employeeId}/period?month=6&year=2026`

### Messages
- `GET /api/messages/employee/{employeeId}` — Paginated (default: `sort=createdAt,desc`)

## Payroll Workflow

1. **Generate** — Admin calls `POST /api/payroll/generate`. System computes payroll for all **ACTIVE** employees and stores staging entries. Duplicate month/year is rejected.
2. **Approve** — Admin calls `POST /api/payroll/{id}/approve`. PostgreSQL `approve_payroll` procedure uses a **cursor** to iterate entries and **INSERT** into `payslips`.
3. **Notify** — **Trigger** `trg_payslip_insert_notify` fires on each insert, creates a `payroll_messages` record, and updates payslip status to `PAID`.

Message format:
```
Dear <FIRSTNAME>, Your salary of <MONTH/YEAR> from <INSTITUTION> <AMOUNT> has been credited to your <EMPLOYEEID> account Successfully.
```

## Postman Quick Test

1. `POST /api/auth/login` with `{ "username": "admin", "password": "admin123" }` — copy `accessToken`
2. `POST /api/payroll/generate` with `Authorization: Bearer <token>` and `{ "month": 6, "year": 2026 }`
3. Note `id` from response
4. `POST /api/payroll/{id}/approve`
5. `GET /api/payroll/runs/{id}/download?format=csv` — saves `payroll_6_2026.csv`
6. `GET /api/payslips/employee/1`
7. `GET /api/messages/employee/1`

## Validation

### Field-level (Bean Validation on DTOs)

| Area | Rules |
|------|-------|
| **Employee** | `@NotBlank`, `@Size`, `@ValidPersonName`, `@Email`, `@ValidRwandanDistrict`, `@ValidRwandanMobile`, `@Past` on DOB |
| **Employment** | `@Pattern` employee code, `@Positive` salary, enum status, `@PastOrPresent` joining date |
| **Cross-field** | `@ValidEmploymentDates` — DOB vs joining date, min age 18, max age 100, institution founding year |
| **Deductions** | `@DecimalMin(0)` / `@DecimalMax(100)`, unique name enforced in service |
| **Payroll period** | `@ValidPayrollPeriod` — month 1–12, year bounds, no future payroll |

### Business rules (service layer)

- Deduction percentages sum ≤ 100%
- Total deductions ≤ gross salary; net salary ≥ 0
- No duplicate payroll/payslip per employee per month/year (409 Conflict)
- Only ACTIVE employees in payroll runs
- Payroll approve-once guard
- Active employment with positive salary required before payroll

### Database constraints (Flyway V3)

- `CHECK` on salary > 0, percentage 0–100, net/gross ≥ 0
- `CHECK` on DOB in past, joining date not future
- UNIQUE on email, employee code, payslip period

### API / authorization

- `GlobalExceptionHandler` — 400 validation, 403 forbidden, 404 not found, 409 conflict
- Employees can only view **their own** payslips and messages (IDOR protection)
- Malformed JSON returns 400, not stack traces

### Trigger guards (Task 5)

- Fires on **INSERT** only, status must be `PENDING`
- Verifies employee exists, net salary ≥ 0
- Skips duplicate messages; rolls back with failed transactions

## Pagination & sorting

List endpoints accept standard Spring Data query parameters:

| Param | Example | Description |
|-------|---------|-------------|
| `page` | `0` | Page index (0-based) |
| `size` | `20` | Page size (max 100) |
| `sort` | `lastName,asc` | Sort field and direction |

**Example:** `GET /api/employees?page=0&size=10&sort=lastName,asc&sort=firstName,asc`

**Response shape:**

```json
{
  "content": [ ... ],
  "page": 0,
  "size": 20,
  "totalElements": 42,
  "totalPages": 3,
  "first": true,
  "last": false,
  "sort": ["lastName,asc"]
}
```

## Scheduling

| Job | Default cron | Config |
|-----|--------------|--------|
| Auto-generate payroll | `0 0 6 1 * *` (1st of month, 06:00) | `payroll.schedule.auto-generate.enabled=true` |
| Approval reminder | `0 0 8 * * MON-FRI` (weekdays 08:00) | `payroll.schedule.approval-reminder.enabled=true` |

- **Auto-generate** — creates payroll for the **previous month** if not already generated (ADMIN still approves manually).
- **Approval reminder** — logs a warning for `GENERATED` runs older than `pending-days-threshold` (default 3 days).

```properties
payroll.schedule.auto-generate.enabled=true
payroll.schedule.auto-generate.cron=0 0 6 1 * *
payroll.schedule.approval-reminder.pending-days-threshold=3
```
