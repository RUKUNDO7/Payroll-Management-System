package com.example.advanced.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = ValidPayrollPeriodValidator.class)
@Target({ElementType.TYPE, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPayrollPeriod {
    String message() default "Invalid payroll month/year";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
