package com.example.advanced.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class ValidPayrollPeriodValidator implements ConstraintValidator<ValidPayrollPeriod, Object> {

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        Integer month;
        Integer year;

        if (value instanceof PayrollPeriod period) {
            month = period.getMonth();
            year = period.getYear();
        } else if (value instanceof com.example.advanced.dto.PayrollGenerateRequest request) {
            month = request.getMonth();
            year = request.getYear();
        } else {
            return false;
        }

        if (month == null || year == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();

        if (month < 1 || month > 12) {
            addViolation(context, "month", "Month must be between 1 and 12");
            return false;
        }

        int maxYear = LocalDate.now().getYear() + ValidationConstants.MAX_PAYROLL_YEAR_OFFSET;
        if (year < ValidationConstants.MIN_PAYROLL_YEAR || year > maxYear) {
            addViolation(context, "year",
                    "Year must be between " + ValidationConstants.MIN_PAYROLL_YEAR + " and " + maxYear);
            return false;
        }

        LocalDate periodEnd = LocalDate.of(year, month, 1).withDayOfMonth(
                LocalDate.of(year, month, 1).lengthOfMonth());
        if (periodEnd.isAfter(LocalDate.now())) {
            addViolation(context, "month",
                    "Cannot run payroll for a period that has not ended yet");
            return false;
        }

        return true;
    }

    private void addViolation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }
}
