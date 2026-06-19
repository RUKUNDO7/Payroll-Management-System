package com.example.advanced.validation;

public final class ValidationConstants {

    public static final int MIN_WORKING_AGE = 18;
    public static final int MAX_PLAUSIBLE_AGE = 100;
    public static final int INSTITUTION_FOUNDED_YEAR = 1994;
    public static final int MIN_PAYROLL_YEAR = 2000;
    public static final int MAX_PAYROLL_YEAR_OFFSET = 1;

    public static final String PERSON_NAME_PATTERN = "^[A-Za-z\\s'-]+$";
    public static final String RWANDAN_MOBILE_PATTERN = "^(\\+?250|0)7[2389]\\d{7}$";
    public static final String EMPLOYEE_CODE_PATTERN = "^[A-Z]{2,10}\\d{3,6}$";

    private ValidationConstants() {
    }
}
