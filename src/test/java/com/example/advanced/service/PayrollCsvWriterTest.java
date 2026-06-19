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
                new BigDecimal("700000.00"),
                new BigDecimal("98000.00"),
                new BigDecimal("98000.00"),
                new BigDecimal("896000.00"),
                new BigDecimal("210000.00"),
                new BigDecimal("42000.00"),
                new BigDecimal("35000.00"),
                new BigDecimal("28000.00"),
                new BigDecimal("385000.00"),
                "PAID",
                6,
                2026
        );

        byte[] csv = PayrollCsvWriter.write(List.of(row));
        String text = new String(csv, StandardCharsets.UTF_8);

        assertTrue(text.contains("EmpId,Name,Base,House,Transport,Gross,Tax,Pension,Medical,Other,NetSalary,Status,Month,Year"));
        assertTrue(text.contains("EMP001"));
        assertTrue(text.contains("Peter Mugisha"));
        assertTrue(text.contains("385000.00"));
        assertTrue(text.contains("PAID"));
    }
}
