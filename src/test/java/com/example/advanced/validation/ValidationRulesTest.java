package com.example.advanced.validation;

import com.example.advanced.entity.Deduction;
import com.example.advanced.entity.DeductionCategory;
import com.example.advanced.exception.BusinessRuleException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationRulesTest {

    private DeductionRulesValidator deductionRulesValidator;

    @BeforeEach
    void setUp() {
        deductionRulesValidator = new DeductionRulesValidator();
    }

    @Test
    void rejectsDeductionPercentagesOver100() {
        List<Deduction> deductions = List.of(
                deduction("EmployeeTax", "60", DeductionCategory.DEDUCTION),
                deduction("Pension", "50", DeductionCategory.DEDUCTION));

        BusinessRuleException ex = assertThrows(BusinessRuleException.class,
                () -> deductionRulesValidator.validateDeductionPercentages(deductions));
        assertTrue(ex.getMessage().contains("cannot exceed 100%"));
    }

    @Test
    void rejectsDeductionsExceedingGross() {
        BigDecimal base = new BigDecimal("1000");
        BigDecimal gross = new BigDecimal("1200");
        BigDecimal totalDeductions = new BigDecimal("1300");

        assertThrows(BusinessRuleException.class,
                () -> deductionRulesValidator.validateDeductionsDoNotExceedGross(base, gross, totalDeductions));
    }

    @Test
    void rejectsFuturePayrollPeriod() {
        LocalDate future = LocalDate.now().plusMonths(2);
        assertThrows(IllegalArgumentException.class,
                () -> DateValidationUtils.assertPayrollPeriodNotInFuture(future.getMonthValue(), future.getYear()));
    }

    @Test
    void rejectsUnderageAtJoining() {
        LocalDate birth = LocalDate.now().minusYears(17);
        LocalDate joining = LocalDate.now().minusMonths(1);

        assertThrows(IllegalArgumentException.class,
                () -> DateValidationUtils.assertBirthBeforeJoining(birth, joining, 18));
    }

    @Test
    void rejectsJoiningBeforeBirth() {
        LocalDate birth = LocalDate.of(2000, 1, 1);
        LocalDate joining = LocalDate.of(1999, 1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> DateValidationUtils.assertBirthBeforeJoining(birth, joining, 18));
    }

    @Test
    void acceptsValidRwandanDistrict() {
        assertTrue(RwandanDistrict.isValid("Gasabo"));
        assertTrue(RwandanDistrict.isValid("MUSANZE"));
        assertFalse(RwandanDistrict.isValid("Kigali"));
    }

    private Deduction deduction(String name, String percentage, DeductionCategory category) {
        Deduction deduction = new Deduction();
        deduction.setName(name);
        deduction.setPercentage(new BigDecimal(percentage));
        deduction.setCategory(category);
        deduction.setActive(true);
        return deduction;
    }
}
