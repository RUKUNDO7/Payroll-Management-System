package com.example.advanced.validation;

import com.example.advanced.entity.Deduction;
import com.example.advanced.entity.DeductionCategory;
import com.example.advanced.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/**
 * Validator class containing business validation rules for payroll processing.
 * Satisfies Indicator 1 (Constraints) and Indicator 2 (User Interaction).
 */
@Component
public class DeductionRulesValidator {

    /**
     * Requirement 15: Validates that the sum of active deduction percentages does not exceed 100%.
     */
    public void validateDeductionPercentages(Collection<Deduction> deductions) {
        BigDecimal totalDeductionPercent = deductions.stream()
                .filter(Deduction::isActive)
                .filter(d -> d.getCategory() == DeductionCategory.DEDUCTION)
                .map(Deduction::getPercentage)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDeductionPercent.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessRuleException(
                    "Sum of active deduction percentages cannot exceed 100% (current total: "
                            + totalDeductionPercent + "%)");
        }
    }

    /**
     * Requirement 15: Validates that total deduction amount does not exceed gross salary,
     * and that the net salary remains non-negative.
     */
    public void validateDeductionsDoNotExceedGross(
            BigDecimal baseSalary,
            BigDecimal grossSalary,
            BigDecimal totalDeductionAmount) {
        if (totalDeductionAmount.compareTo(grossSalary) > 0) {
            throw new BusinessRuleException(
                    "Total deductions (" + totalDeductionAmount + ") cannot exceed gross salary (" + grossSalary + ")");
        }
        if (baseSalary.subtract(totalDeductionAmount).compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("Net salary cannot be negative after applying deductions");
        }
    }

    /**
     * Helper to sum up deduction amounts computed from base salary.
     */
    public BigDecimal sumDeductionAmounts(BigDecimal baseSalary, Collection<Deduction> deductions) {
        return deductions.stream()
                .filter(Deduction::isActive)
                .filter(d -> d.getCategory() == DeductionCategory.DEDUCTION)
                .map(d -> baseSalary.multiply(d.getPercentage())
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
