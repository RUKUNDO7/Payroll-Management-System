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
    void computesPeterExampleFromSpec() {
        PayrollCalculator.PayrollComputation result =
                calculator.compute(new BigDecimal("700000.00"), deductions);

        assertEquals(new BigDecimal("700000.00"), result.baseSalary());
        assertEquals(new BigDecimal("98000.00"), result.house());
        assertEquals(new BigDecimal("98000.00"), result.transport());
        assertEquals(new BigDecimal("896000.00"), result.gross());
        assertEquals(new BigDecimal("210000.00"), result.tax());
        assertEquals(new BigDecimal("42000.00"), result.pension());
        assertEquals(new BigDecimal("35000.00"), result.medical());
        assertEquals(new BigDecimal("28000.00"), result.other());
        assertEquals(new BigDecimal("385000.00"), result.netSalary());
    }

    private Deduction deduction(String name, String percentage, DeductionCategory category) {
        Deduction deduction = new Deduction();
        deduction.setName(name);
        deduction.setPercentage(new BigDecimal(percentage));
        deduction.setCategory(category);
        return deduction;
    }
}
