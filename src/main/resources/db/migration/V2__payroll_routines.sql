-- V2: Database routines for payroll approval messaging
-- Uses: TRIGGER (on payslip insert), PROCEDURE (approve_payroll), CURSOR (iterate payroll entries)

CREATE OR REPLACE FUNCTION format_payroll_period(p_month INTEGER, p_year INTEGER)
RETURNS TEXT AS $$
DECLARE
    month_names TEXT[] := ARRAY[
        'January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'
    ];
BEGIN
    RETURN month_names[p_month] || '/' || p_year::TEXT;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

CREATE OR REPLACE FUNCTION notify_employee_on_payslip_insert()
RETURNS TRIGGER AS $$
DECLARE
    v_first_name TEXT;
    v_period TEXT;
    v_message TEXT;
    v_institution TEXT;
BEGIN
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
    WHERE id = NEW.id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_payslip_insert_notify
    AFTER INSERT ON payslips
    FOR EACH ROW
    EXECUTE FUNCTION notify_employee_on_payslip_insert();

CREATE OR REPLACE PROCEDURE approve_payroll(
    p_run_id BIGINT,
    p_institution TEXT
)
LANGUAGE plpgsql
AS $$
DECLARE
    entry_rec RECORD;
    payslip_cur CURSOR FOR
        SELECT pe.*
        FROM payroll_entries pe
        WHERE pe.payroll_run_id = p_run_id;
BEGIN
    IF NOT EXISTS (SELECT 1 FROM payroll_runs WHERE id = p_run_id) THEN
        RAISE EXCEPTION 'Payroll run not found: %', p_run_id;
    END IF;

    IF EXISTS (SELECT 1 FROM payroll_runs WHERE id = p_run_id AND status = 'APPROVED') THEN
        RAISE EXCEPTION 'Payroll run already approved: %', p_run_id;
    END IF;

    PERFORM set_config('payroll.institution', p_institution, true);

    OPEN payslip_cur;
    LOOP
        FETCH payslip_cur INTO entry_rec;
        EXIT WHEN NOT FOUND;

        IF EXISTS (
            SELECT 1 FROM payslips
            WHERE employee_id = entry_rec.employee_id
              AND month = entry_rec.month
              AND year = entry_rec.year
        ) THEN
            RAISE EXCEPTION 'Duplicate payslip for employee % in %/%',
                entry_rec.employee_code, entry_rec.month, entry_rec.year;
        END IF;

        INSERT INTO payslips (
            employee_id, employment_id, payroll_run_id,
            employee_code, employee_name,
            base_salary, house, transport, gross,
            tax, pension, medical, other_deduction, net_salary,
            status, month, year, created_at, updated_at
        ) VALUES (
            entry_rec.employee_id, entry_rec.employment_id, entry_rec.payroll_run_id,
            entry_rec.employee_code, entry_rec.employee_name,
            entry_rec.base_salary, entry_rec.house, entry_rec.transport, entry_rec.gross,
            entry_rec.tax, entry_rec.pension, entry_rec.medical, entry_rec.other_deduction, entry_rec.net_salary,
            'PENDING', entry_rec.month, entry_rec.year, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
        );
    END LOOP;
    CLOSE payslip_cur;

    UPDATE payroll_runs
    SET status = 'APPROVED', updated_at = CURRENT_TIMESTAMP
    WHERE id = p_run_id;
END;
$$;
