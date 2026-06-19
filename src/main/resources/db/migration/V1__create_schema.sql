-- V1: Core schema for Rwanda ERP Payroll Management System

CREATE TABLE employees (
    id              BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    district        VARCHAR(100) NOT NULL,
    mobile          VARCHAR(30) NOT NULL,
    date_of_birth   DATE NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE employments (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL UNIQUE REFERENCES employees(id) ON DELETE CASCADE,
    employee_code   VARCHAR(50) NOT NULL UNIQUE,
    department      VARCHAR(150) NOT NULL,
    position        VARCHAR(150) NOT NULL,
    salary          NUMERIC(15, 2) NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'INACTIVE')),
    joining_date    DATE NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE deductions (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    percentage      NUMERIC(5, 2) NOT NULL,
    category        VARCHAR(20) NOT NULL CHECK (category IN ('ALLOWANCE', 'DEDUCTION')),
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(100) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    role            VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'EMPLOYEE')),
    employee_id     BIGINT REFERENCES employees(id) ON DELETE SET NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE payroll_runs (
    id              BIGSERIAL PRIMARY KEY,
    month           INTEGER NOT NULL CHECK (month BETWEEN 1 AND 12),
    year            INTEGER NOT NULL CHECK (year >= 2000),
    status          VARCHAR(20) NOT NULL CHECK (status IN ('GENERATED', 'APPROVED')),
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payroll_run_period UNIQUE (month, year)
);

CREATE TABLE payroll_entries (
    id              BIGSERIAL PRIMARY KEY,
    payroll_run_id  BIGINT NOT NULL REFERENCES payroll_runs(id) ON DELETE CASCADE,
    employee_id     BIGINT NOT NULL REFERENCES employees(id),
    employment_id   BIGINT NOT NULL REFERENCES employments(id),
    employee_code   VARCHAR(50) NOT NULL,
    employee_name   VARCHAR(200) NOT NULL,
    base_salary     NUMERIC(15, 2) NOT NULL,
    house           NUMERIC(15, 2) NOT NULL,
    transport       NUMERIC(15, 2) NOT NULL,
    gross           NUMERIC(15, 2) NOT NULL,
    tax             NUMERIC(15, 2) NOT NULL,
    pension         NUMERIC(15, 2) NOT NULL,
    medical         NUMERIC(15, 2) NOT NULL,
    other_deduction NUMERIC(15, 2) NOT NULL,
    net_salary      NUMERIC(15, 2) NOT NULL,
    month           INTEGER NOT NULL,
    year            INTEGER NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payroll_entry_employee_period UNIQUE (employee_id, month, year)
);

CREATE TABLE payslips (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employees(id),
    employment_id   BIGINT NOT NULL REFERENCES employments(id),
    payroll_run_id  BIGINT REFERENCES payroll_runs(id),
    employee_code   VARCHAR(50) NOT NULL,
    employee_name   VARCHAR(200) NOT NULL,
    base_salary     NUMERIC(15, 2) NOT NULL,
    house           NUMERIC(15, 2) NOT NULL,
    transport       NUMERIC(15, 2) NOT NULL,
    gross           NUMERIC(15, 2) NOT NULL,
    tax             NUMERIC(15, 2) NOT NULL,
    pension         NUMERIC(15, 2) NOT NULL,
    medical         NUMERIC(15, 2) NOT NULL,
    other_deduction NUMERIC(15, 2) NOT NULL,
    net_salary      NUMERIC(15, 2) NOT NULL,
    status          VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'PAID')),
    month           INTEGER NOT NULL,
    year            INTEGER NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payslip_employee_period UNIQUE (employee_id, month, year)
);

CREATE TABLE payroll_messages (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employees(id),
    payslip_id      BIGINT UNIQUE REFERENCES payslips(id) ON DELETE CASCADE,
    message         TEXT NOT NULL,
    month           INTEGER NOT NULL,
    year            INTEGER NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_employments_status ON employments(status);
CREATE INDEX idx_payslips_employee ON payslips(employee_id);
CREATE INDEX idx_payroll_entries_run ON payroll_entries(payroll_run_id);
CREATE INDEX idx_payroll_messages_employee ON payroll_messages(employee_id);
