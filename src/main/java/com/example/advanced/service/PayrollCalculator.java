package com.example.advanced.service;

import com.example.advanced.entity.Deduction;
import com.example.advanced.exception.BusinessRuleException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/**
 * Rwanda ERP payroll formulas:
 * Gross = Base + House + Transport (allowances = 14% of base, rounded to nearest 1,000 RWF)
 * Deductions = 30% + 6% + 5% + 4% of base (displayed on payslip)
 * Net = Gross - Deductions - 1% of base
 */
@Component
public class PayrollCalculator {

    private static final int SCALE = 2;
    private static final BigDecimal THOUSAND = new BigDecimal("1000");
    private static final BigDecimal BASE_LEVY_PERCENT = new BigDecimal("1");

    @Value("${payroll.formula.allowance-rounding:1000}")
    private BigDecimal allowanceRoundingUnit = THOUSAND;

    public PayrollComputation compute(BigDecimal baseSalary, Map<String, Deduction> deductions) {
        BigDecimal houseRate = getRate(deductions, "house");
        BigDecimal transportRate = getRate(deductions, "transport");
        BigDecimal taxRate = getRate(deductions, "employeetax");
        BigDecimal pensionRate = getRate(deductions, "pension");
        BigDecimal medicalRate = getRate(deductions, "medicalinsurance");
        BigDecimal otherRate = getRate(deductions, "others");

        BigDecimal house = roundAllowance(percentageOf(baseSalary, houseRate));
        BigDecimal transport = roundAllowance(percentageOf(baseSalary, transportRate));
        BigDecimal gross = baseSalary.add(house).add(transport);

        BigDecimal tax = percentageOf(baseSalary, taxRate);
        BigDecimal pension = percentageOf(baseSalary, pensionRate);
        BigDecimal medical = percentageOf(baseSalary, medicalRate);
        BigDecimal other = percentageOf(baseSalary, otherRate);
        BigDecimal totalDeductions = tax.add(pension).add(medical).add(other);
        BigDecimal baseLevy = percentageOf(baseSalary, BASE_LEVY_PERCENT);
        BigDecimal netSalary = gross.subtract(totalDeductions).subtract(baseLevy);

        if (netSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException(
                    "Computed net salary is negative (" + netSalary + "). Reduce deduction percentages.");
        }

        if (totalDeductions.add(baseLevy).compareTo(gross) > 0) {
            throw new BusinessRuleException(
                    "Total deductions (" + totalDeductions.add(baseLevy) + ") exceed gross salary (" + gross + ")");
        }

        return new PayrollComputation(baseSalary, house, transport, gross, tax, pension, medical, other, netSalary);
    }

    private BigDecimal roundAllowance(BigDecimal amount) {
        if (allowanceRoundingUnit.compareTo(BigDecimal.ZERO) <= 0) {
            return amount;
        }
        return amount
                .divide(allowanceRoundingUnit, 0, RoundingMode.HALF_UP)
                .multiply(allowanceRoundingUnit)
                .setScale(SCALE, RoundingMode.UNNECESSARY);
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
