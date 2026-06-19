package com.example.advanced.service;

import com.example.advanced.dto.PayrollExportRow;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PayrollCsvWriterTest {

    @Test
    void writesHeaderAndRows() {
        PayrollExportRow row = new PayrollExportRow(
                "EMP001",
                "Peter Mugisha",
                new BigDecimal("70000.00"),
                new BigDecimal("10000.00"),
                new BigDecimal("10000.00"),
                new BigDecimal("90000.00"),
                new BigDecimal("21000.00"),
                new BigDecimal("4200.00"),
                new BigDecimal("3500.00"),
                new BigDecimal("2800.00"),
                new BigDecimal("57800.00"),
                "PAID",
                6,
                2026
        );

        byte[] csv = PayrollCsvWriter.write(List.of(row));
        String text = new String(csv, StandardCharsets.UTF_8);

        assertTrue(text.contains("EmpId,Name,Base,House,Transport,Gross,Tax,Pension,Medical,Other,NetSalary,Status,Month,Year"));
        assertTrue(text.contains("EMP001"));
        assertTrue(text.contains("Peter Mugisha"));
        assertTrue(text.contains("57800.00"));
        assertTrue(text.contains("PAID"));
    }
}
