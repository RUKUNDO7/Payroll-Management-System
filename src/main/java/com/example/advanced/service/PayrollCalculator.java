package com.example.advanced.service;

import com.example.advanced.entity.Deduction;
import com.example.advanced.entity.DeductionCategory;
import com.example.advanced.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Applies Rwanda ERP payroll formulas:
 * Gross = base + house + transport; Net = base - (tax + pension + medical + others).
 */
@Component
public class PayrollCalculator {

    private static final int SCALE = 2;

    public PayrollComputation compute(BigDecimal baseSalary, Map<String, Deduction> deductions) {
        BigDecimal houseRate = getRate(deductions, "house");
        BigDecimal transportRate = getRate(deductions, "transport");
        BigDecimal taxRate = getRate(deductions, "employeetax");
        BigDecimal pensionRate = getRate(deductions, "pension");
        BigDecimal medicalRate = getRate(deductions, "medicalinsurance");
        BigDecimal otherRate = getRate(deductions, "others");

        // Allowances added to base salary
        BigDecimal house = percentageOf(baseSalary, houseRate);
        BigDecimal transport = percentageOf(baseSalary, transportRate);
        BigDecimal gross = baseSalary.add(house).add(transport);

        // Deductions taken from base salary only
        BigDecimal tax = percentageOf(baseSalary, taxRate);
        BigDecimal pension = percentageOf(baseSalary, pensionRate);
        BigDecimal medical = percentageOf(baseSalary, medicalRate);
        BigDecimal other = percentageOf(baseSalary, otherRate);
        BigDecimal totalDeductions = tax.add(pension).add(medical).add(other);
        BigDecimal netSalary = baseSalary.subtract(totalDeductions);

        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException(
                    "Computed net salary is negative (" + netSalary + "). Reduce deduction percentages.");
        }

        if (totalDeductions.compareTo(gross) > 0) {
            throw new BusinessRuleException(
                    "Total deductions (" + totalDeductions + ") exceed gross salary (" + gross + ")");
        }

        return new PayrollComputation(baseSalary, house, transport, gross, tax, pension, medical, other, netSalary);
    }

    private BigDecimal getRate(Map<String, Deduction> deductions, String key) {
        Deduction deduction = deductions.get(key);
        if (deduction == null) {
            throw new BusinessRuleException("Missing active deduction configuration: " + key);
        }
        return deduction.getPercentage();
    }

    private BigDecimal percentageOf(BigDecimal base, BigDecimal rate) {
        return base.multiply(rate)
                .divide(BigDecimal.valueOf(100), SCALE, RoundingMode.HALF_UP);
    }

    public record PayrollComputation(
            BigDecimal baseSalary,
            BigDecimal house,
            BigDecimal transport,
            BigDecimal gross,
            BigDecimal tax,
            BigDecimal pension,
            BigDecimal medical,
            BigDecimal other,
            BigDecimal netSalary
    ) {
        public BigDecimal totalDeductions() {
            return tax.add(pension).add(medical).add(other);
        }
    }
}
