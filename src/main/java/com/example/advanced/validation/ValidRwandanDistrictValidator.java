package com.example.advanced.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidRwandanDistrictValidator implements ConstraintValidator<ValidRwandanDistrict, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return RwandanDistrict.isValid(value);
    }
}
