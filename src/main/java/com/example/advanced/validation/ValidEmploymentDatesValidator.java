package com.example.advanced.validation;

import com.example.advanced.dto.EmployeeRequest;
import com.example.advanced.dto.EmploymentRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class ValidEmploymentDatesValidator implements ConstraintValidator<ValidEmploymentDates, EmployeeRequest> {

    @Override
    public boolean isValid(EmployeeRequest request, ConstraintValidatorContext context) {
        if (request == null || request.getDateOfBirth() == null || request.getEmployment() == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        LocalDate birthDate = request.getDateOfBirth();
        EmploymentRequest employment = request.getEmployment();
        LocalDate joiningDate = employment.getJoiningDate();

        if (joiningDate == null) {
            return true;
        }

        if (!birthDate.isBefore(joiningDate)) {
            addNestedViolation(context, "joiningDate", "Joining date must be after date of birth");
            return false;
        }

        int ageAtJoining = DateValidationUtils.ageAt(birthDate, joiningDate);
        if (ageAtJoining < ValidationConstants.MIN_WORKING_AGE) {
            addViolation(context, "dateOfBirth",
                    "Employee must be at least " + ValidationConstants.MIN_WORKING_AGE
                            + " years old at joining date");
            return false;
        }

        int currentAge = DateValidationUtils.currentAge(birthDate);
        if (currentAge > ValidationConstants.MAX_PLAUSIBLE_AGE) {
            addViolation(context, "dateOfBirth",
                    "Date of birth implies an implausible age (maximum " + ValidationConstants.MAX_PLAUSIBLE_AGE + ")");
            return false;
        }

        LocalDate institutionStart = LocalDate.of(ValidationConstants.INSTITUTION_FOUNDED_YEAR, 1, 1);
        if (joiningDate.isBefore(institutionStart)) {
            addNestedViolation(context, "joiningDate",
                    "Joining date cannot be before " + ValidationConstants.INSTITUTION_FOUNDED_YEAR);
            return false;
        }

        return true;
    }

    private void addViolation(ConstraintValidatorContext context, String field, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }

    private void addNestedViolation(ConstraintValidatorContext context, String employmentField, String message) {
        context.buildConstraintViolationWithTemplate(message)
                .addPropertyNode("employment")
                .addPropertyNode(employmentField)
                .addConstraintViolation();
    }
}
