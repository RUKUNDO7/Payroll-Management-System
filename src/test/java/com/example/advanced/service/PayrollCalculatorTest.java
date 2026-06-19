package com.example.advanced.service;

import com.example.advanced.entity.Deduction;
import com.example.advanced.entity.DeductionCategory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayrollCalculatorTest {

    private PayrollCalculator calculator;
    private Map<String, Deduction> deductions;

    @BeforeEach
    void setUp() {
        calculator = new PayrollCalculator();
        deductions = new HashMap<>();
        deductions.put("house", deduction("House", "14", DeductionCategory.ALLOWANCE));
        deductions.put("transport", deduction("Transport", "14", DeductionCategory.ALLOWANCE));
        deductions.put("employeetax", deduction("EmployeeTax", "30", DeductionCategory.DEDUCTION));
        deductions.put("pension", deduction("Pension", "6", DeductionCategory.DEDUCTION));
        deductions.put("medicalinsurance", deduction("MedicalInsurance", "5", DeductionCategory.DEDUCTION));
        deductions.put("others", deduction("Others", "4", DeductionCategory.DEDUCTION));
    }

    @Test
    void computesPeterExamExampleAt70kBase() {
        PayrollCalculator.PayrollComputation result =
                calculator.compute(new BigDecimal("70000.00"), deductions);

        assertEquals(new BigDecimal("70000.00"), result.baseSalary());
        assertEquals(new BigDecimal("10000.00"), result.house());
        assertEquals(new BigDecimal("10000.00"), result.transport());
        assertEquals(new BigDecimal("90000.00"), result.gross());
        assertEquals(new BigDecimal("21000.00"), result.tax());
        assertEquals(new BigDecimal("4200.00"), result.pension());
        assertEquals(new BigDecimal("3500.00"), result.medical());
        assertEquals(new BigDecimal("2800.00"), result.other());
        assertEquals(new BigDecimal("57800.00"), result.netSalary());
    }

    @Test
    void computesLargeBaseWithoutChangingRoundedAllowances() {
        PayrollCalculator.PayrollComputation result =
                calculator.compute(new BigDecimal("700000.00"), deductions);

        assertEquals(new BigDecimal("700000.00"), result.baseSalary());
        assertEquals(new BigDecimal("98000.00"), result.house());
        assertEquals(new BigDecimal("98000.00"), result.transport());
        assertEquals(new BigDecimal("896000.00"), result.gross());
        assertEquals(new BigDecimal("574000.00"), result.netSalary());
    }

    private Deduction deduction(String name, String percentage, DeductionCategory category) {
        Deduction deduction = new Deduction();
        deduction.setName(name);
        deduction.setPercentage(new BigDecimal(percentage));
        deduction.setCategory(category);
        return deduction;
    }
}
