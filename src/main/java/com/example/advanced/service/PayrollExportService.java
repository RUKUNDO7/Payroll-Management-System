package com.example.advanced.service;

import com.example.advanced.dto.PayrollDownload;
import com.example.advanced.dto.PayrollExportRow;
import com.example.advanced.entity.PayrollRun;
import com.example.advanced.entity.PayrollRunStatus;
import com.example.advanced.exception.BusinessRuleException;
import com.example.advanced.exception.ResourceNotFoundException;
import com.example.advanced.repository.PayrollEntryRepository;
import com.example.advanced.repository.PayrollRunRepository;
import com.example.advanced.repository.PayslipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PayrollExportService {

    private final PayrollRunRepository payrollRunRepository;
    private final PayrollEntryRepository payrollEntryRepository;
    private final PayslipRepository payslipRepository;

    public PayrollExportService(
            PayrollRunRepository payrollRunRepository,
            PayrollEntryRepository payrollEntryRepository,
            PayslipRepository payslipRepository) {
        this.payrollRunRepository = payrollRunRepository;
        this.payrollEntryRepository = payrollEntryRepository;
        this.payslipRepository = payslipRepository;
    }

    /** Exports approved payslips when available; otherwise staging entries from a GENERATED run. */
    public PayrollDownload downloadPayrollRun(Long payrollRunId, String format) {
        PayrollCsvWriter.assertSupportedFormat(format);

        PayrollRun payrollRun = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll run not found with id: " + payrollRunId));

        List<PayrollExportRow> rows = loadRows(payrollRun);
        if (rows.isEmpty()) {
            throw new BusinessRuleException("No payroll data to download for run id: " + payrollRunId);
        }

        byte[] content = PayrollCsvWriter.write(rows);
        String filename = "payroll_%d_%d.csv".formatted(payrollRun.getMonth(), payrollRun.getYear());
        return new PayrollDownload(content, filename, "text/csv");
    }

    private List<PayrollExportRow> loadRows(PayrollRun payrollRun) {
        List<PayrollExportRow> payslipRows = payslipRepository.findByPayrollRunId(payrollRun.getId()).stream()
                .map(PayrollExportMapper::fromPayslip)
                .toList();

        if (!payslipRows.isEmpty()) {
            return PayrollExportMapper.sortByEmployeeId(payslipRows);
        }

        if (payrollRun.getStatus() == PayrollRunStatus.GENERATED) {
            return PayrollExportMapper.sortByEmployeeId(
                    payrollEntryRepository.findByPayrollRunId(payrollRun.getId()).stream()
                            .map(PayrollExportMapper::fromEntry)
                            .toList());
        }

        return List.of();
    }
}
