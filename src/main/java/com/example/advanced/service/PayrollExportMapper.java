package com.example.advanced.service;

import com.example.advanced.dto.PayrollExportRow;
import com.example.advanced.entity.PayrollEntry;
import com.example.advanced.entity.Payslip;

import java.util.List;

final class PayrollExportMapper {

    private PayrollExportMapper() {
    }

    static PayrollExportRow fromEntry(PayrollEntry entry) {
        return new PayrollExportRow(
                entry.getEmployeeCode(),
                entry.getEmployeeName(),
                entry.getBaseSalary(),
                entry.getHouse(),
                entry.getTransport(),
                entry.getGross(),
                entry.getTax(),
                entry.getPension(),
                entry.getMedical(),
                entry.getOther(),
                entry.getNetSalary(),
                "GENERATED",
                entry.getMonth(),
                entry.getYear()
        );
    }

    static PayrollExportRow fromPayslip(Payslip payslip) {
        return new PayrollExportRow(
                payslip.getEmployeeCode(),
                payslip.getEmployeeName(),
                payslip.getBaseSalary(),
                payslip.getHouse(),
                payslip.getTransport(),
                payslip.getGross(),
                payslip.getTax(),
                payslip.getPension(),
                payslip.getMedical(),
                payslip.getOther(),
                payslip.getNetSalary(),
                payslip.getStatus().name(),
                payslip.getMonth(),
                payslip.getYear()
        );
    }

    static List<PayrollExportRow> sortByEmployeeId(List<PayrollExportRow> rows) {
        return rows.stream()
                .sorted((a, b) -> a.empId().compareToIgnoreCase(b.empId()))
                .toList();
    }
}
