package com.example.advanced.validation;

import java.time.LocalDate;
import java.time.Period;

public final class DateValidationUtils {

    private DateValidationUtils() {
    }

    public static int ageAt(LocalDate birthDate, LocalDate onDate) {
        return Period.between(birthDate, onDate).getYears();
    }

    public static int currentAge(LocalDate birthDate) {
        return ageAt(birthDate, LocalDate.now());
    }

    public static void assertMinimumWorkingAge(LocalDate birthDate, LocalDate referenceDate, int minAge) {
        int age = ageAt(birthDate, referenceDate);
        if (age < minAge) {
            throw new IllegalArgumentException(
                    "Employee must be at least " + minAge + " years old at joining date (current age: " + age + ")");
        }
    }

    public static void assertMaximumPlausibleAge(LocalDate birthDate, int maxAge) {
        int age = currentAge(birthDate);
        if (age > maxAge) {
            throw new IllegalArgumentException(
                    "Date of birth implies an implausible age (" + age + " years). Maximum allowed: " + maxAge);
        }
    }

    public static void assertBirthBeforeJoining(LocalDate birthDate, LocalDate joiningDate, int minAge) {
        if (!birthDate.isBefore(joiningDate)) {
            throw new IllegalArgumentException("Date of birth must be before joining date");
        }
        assertMinimumWorkingAge(birthDate, joiningDate, minAge);
    }

    public static void assertJoiningNotBeforeInstitution(LocalDate joiningDate, int foundedYear) {
        LocalDate institutionStart = LocalDate.of(foundedYear, 1, 1);
        if (joiningDate.isBefore(institutionStart)) {
            throw new IllegalArgumentException(
                    "Joining date cannot be before institution founding year (" + foundedYear + ")");
        }
    }

    public static void assertPayrollPeriodNotInFuture(int month, int year) {
        LocalDate periodEnd = LocalDate.of(year, month, 1).withDayOfMonth(
                LocalDate.of(year, month, 1).lengthOfMonth());
        if (periodEnd.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Cannot run payroll for a period that has not ended yet: " + month + "/" + year);
        }
    }

    public static void assertValidPayrollYear(int year, int minYear, int maxYearOffset) {
        int maxYear = LocalDate.now().getYear() + maxYearOffset;
        if (year < minYear || year > maxYear) {
            throw new IllegalArgumentException(
                    "Payroll year must be between " + minYear + " and " + maxYear);
        }
    }
}
