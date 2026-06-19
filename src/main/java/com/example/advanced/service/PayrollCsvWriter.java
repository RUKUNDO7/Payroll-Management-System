package com.example.advanced.service;

import com.example.advanced.dto.PayrollExportRow;
import com.example.advanced.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

/** Builds CSV content for payroll download. */
final class PayrollCsvWriter {

    private static final String HEADER =
            "EmpId,Name,Base,House,Transport,Gross,Tax,Pension,Medical,Other,NetSalary,Status,Month,Year";

    private PayrollCsvWriter() {
    }

    static byte[] write(List<PayrollExportRow> rows) {
        String body = rows.stream()
                .map(PayrollCsvWriter::toLine)
                .collect(Collectors.joining("\n"));
        String csv = HEADER + "\n" + body + "\n";
        // BOM helps Excel open UTF-8 correctly on Windows
        byte[] bom = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] content = csv.getBytes(StandardCharsets.UTF_8);
        byte[] withBom = new byte[bom.length + content.length];
        System.arraycopy(bom, 0, withBom, 0, bom.length);
        System.arraycopy(content, 0, withBom, bom.length, content.length);
        return withBom;
    }

    private static String toLine(PayrollExportRow row) {
        return String.join(",",
                escape(row.empId()),
                escape(row.name()),
                decimal(row.base()),
                decimal(row.house()),
                decimal(row.transport()),
                decimal(row.gross()),
                decimal(row.tax()),
                decimal(row.pension()),
                decimal(row.medical()),
                decimal(row.other()),
                decimal(row.netSalary()),
                escape(row.status()),
                String.valueOf(row.month()),
                String.valueOf(row.year())
        );
    }

    private static String decimal(BigDecimal value) {
        return value == null ? "" : value.toPlainString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    static void assertSupportedFormat(String format) {
        if (!"csv".equalsIgnoreCase(format)) {
            throw new BusinessRuleException("Unsupported download format: " + format + ". Supported: csv");
        }
    }
}
