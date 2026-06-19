package com.example.advanced.dto;

import java.math.BigDecimal;

/** Flat row used for CSV payroll export. */
public record PayrollExportRow(
        String empId,
        String name,
        BigDecimal base,
        BigDecimal house,
        BigDecimal transport,
        BigDecimal gross,
        BigDecimal tax,
        BigDecimal pension,
        BigDecimal medical,
        BigDecimal other,
        BigDecimal netSalary,
        String status,
        Integer month,
        Integer year
) {
}
