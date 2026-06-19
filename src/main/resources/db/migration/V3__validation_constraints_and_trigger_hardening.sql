-- V3: Additional database constraints and hardened payslip notification trigger

ALTER TABLE employments
    ADD CONSTRAINT chk_employment_salary_positive CHECK (salary > 0);

ALTER TABLE deductions
    ADD CONSTRAINT chk_deduction_percentage_range CHECK (percentage >= 0 AND percentage <= 100);

ALTER TABLE payroll_entries
    ADD CONSTRAINT chk_payroll_entry_month CHECK (month BETWEEN 1 AND 12),
    ADD CONSTRAINT chk_payroll_entry_net_non_negative CHECK (net_salary >= 0),
    ADD CONSTRAINT chk_payroll_entry_gross_non_negative CHECK (gross >= 0);

ALTER TABLE payslips
    ADD CONSTRAINT chk_payslip_month CHECK (month BETWEEN 1 AND 12),
    ADD CONSTRAINT chk_payslip_net_non_negative CHECK (net_salary >= 0),
    ADD CONSTRAINT chk_payslip_gross_non_negative CHECK (gross >= 0);

ALTER TABLE employees
    ADD CONSTRAINT chk_employee_dob_past CHECK (date_of_birth < CURRENT_DATE);

ALTER TABLE employments
    ADD CONSTRAINT chk_employment_joining_not_future CHECK (joining_date <= CURRENT_DATE);

CREATE OR REPLACE FUNCTION notify_employee_on_payslip_insert()
RETURNS TRIGGER AS $$
DECLARE
    v_first_name TEXT;
    v_period TEXT;
    v_message TEXT;
    v_institution TEXT;
    v_employee_exists BOOLEAN;
BEGIN
    IF TG_OP <> 'INSERT' THEN
        RETURN NEW;
    END IF;

    IF NEW.status IS DISTINCT FROM 'PENDING' THEN
        RETURN NEW;
    END IF;

    IF NEW.net_salary < 0 THEN
        RAISE EXCEPTION 'Cannot notify for negative net salary on payslip %', NEW.id;
    END IF;

    SELECT EXISTS(SELECT 1 FROM employees e WHERE e.id = NEW.employee_id)
    INTO v_employee_exists;

    IF NOT v_employee_exists THEN
        RAISE EXCEPTION 'Employee % not found for payslip notification', NEW.employee_id;
    END IF;

    IF EXISTS (SELECT 1 FROM payroll_messages pm WHERE pm.payslip_id = NEW.id) THEN
        RETURN NEW;
    END IF;

    SELECT e.first_name INTO v_first_name
    FROM employees e
    WHERE e.id = NEW.employee_id;

    v_institution := current_setting('payroll.institution', true);
    IF v_institution IS NULL OR v_institution = '' THEN
        v_institution := 'Government of Rwanda';
    END IF;

    v_period := format_payroll_period(NEW.month, NEW.year);

    v_message := 'Dear ' || v_first_name
        || ', Your salary of ' || v_period
        || ' from ' || v_institution || ' '
        || NEW.net_salary::TEXT
        || ' has been credited to your '
        || NEW.employee_code || ' account Successfully.';

    INSERT INTO payroll_messages (employee_id, payslip_id, message, month, year, created_at)
    VALUES (NEW.employee_id, NEW.id, v_message, NEW.month, NEW.year, CURRENT_TIMESTAMP);

    UPDATE payslips
    SET status = 'PAID', updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.id AND status = 'PENDING';

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
