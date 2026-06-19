package com.example.advanced.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidPersonNameValidator implements ConstraintValidator<ValidPersonName, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return value.matches(ValidationConstants.PERSON_NAME_PATTERN);
    }
}
