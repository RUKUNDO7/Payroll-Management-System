package com.example.advanced.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void rejectsInvalidMobileNumber() {
        EmployeeRequest request = validRequest();
        request.setMobile("12345");

        Set<ConstraintViolation<EmployeeRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("mobile")));
    }

    @Test
    void rejectsInvalidDistrict() {
        EmployeeRequest request = validRequest();
        request.setDistrict("Kigali");

        Set<ConstraintViolation<EmployeeRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("district")));
    }

    @Test
    void rejectsNameWithDigits() {
        EmployeeRequest request = validRequest();
        request.setFirstName("Peter2");

        Set<ConstraintViolation<EmployeeRequest>> violations = validator.validate(request);
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("firstName")));
    }

    @Test
    void rejectsUnderageAtJoining() {
        EmployeeRequest request = validRequest();
        request.setDateOfBirth(LocalDate.now().minusYears(17));
        request.getEmployment().setJoiningDate(LocalDate.now().minusMonths(1));

        Set<ConstraintViolation<EmployeeRequest>> violations = validator.validate(request);
        assertFalse(violations.isEmpty());
    }

    private EmployeeRequest validRequest() {
        EmployeeRequest request = new EmployeeRequest();
        request.setFirstName("Peter");
        request.setLastName("Mugisha");
        request.setEmail("peter.mugisha@gov.rw");
        request.setDistrict("GASABO");
        request.setMobile("+250788123456");
        request.setDateOfBirth(LocalDate.of(1985, 3, 15));

        EmploymentRequest employment = new EmploymentRequest();
        employment.setEmployeeId("EMP001");
        employment.setDepartment("Finance");
        employment.setPosition("Accountant");
        employment.setSalary(new BigDecimal("700000"));
        employment.setStatus(com.example.advanced.entity.EmploymentStatus.ACTIVE);
        employment.setJoiningDate(LocalDate.of(2018, 1, 10));
        request.setEmployment(employment);
        return request;
    }
}
