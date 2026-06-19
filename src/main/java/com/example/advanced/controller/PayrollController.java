package com.example.advanced.controller;

import com.example.advanced.dto.PageResponse;
import com.example.advanced.dto.PayrollDownload;
import com.example.advanced.dto.PayrollGenerateRequest;
import com.example.advanced.dto.PayrollRunResponse;
import com.example.advanced.dto.PayrollRunSummaryResponse;
import com.example.advanced.service.PayrollExportService;
import com.example.advanced.service.PayrollService;
import com.example.advanced.validation.PayrollPeriod;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payroll")
@Tag(name = "Payroll Management")
@Validated
public class PayrollController {

    private final PayrollService payrollService;
    private final PayrollExportService payrollExportService;

    public PayrollController(PayrollService payrollService, PayrollExportService payrollExportService) {
        this.payrollService = payrollService;
        this.payrollExportService = payrollExportService;
    }

    /**
     * Requirement 13: POST Endpoint for triggering payroll generation.
     * Accessible by ADMIN.
     */
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Generate payroll for all active employees for a given month/year")
    public PayrollRunResponse generate(@Valid @RequestBody PayrollGenerateRequest request) {
        return payrollService.generatePayroll(request);
    }

    @PostMapping("/{payrollRunId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve payroll run and credit employee salaries via DB routine")
    public PayrollRunResponse approve(@PathVariable @Min(1) Long payrollRunId) {
        return payrollService.approvePayroll(payrollRunId);
    }

    @GetMapping("/runs")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all payroll runs (paginated, sortable)")
    public PageResponse<PayrollRunSummaryResponse> listRuns(
            @PageableDefault(size = 12, sort = "year", direction = Sort.Direction.DESC) Pageable pageable) {
        return payrollService.findAllPayrollRuns(pageable);
    }

    @GetMapping("/runs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get payroll run by ID")
    public PayrollRunResponse getPayrollRun(@PathVariable @Min(1) Long id) {
        return payrollService.getPayrollRun(id);
    }

    @GetMapping("/runs/period")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get payroll run by month and year")
    public PayrollRunResponse getPayrollRunByPeriod(@Valid @ModelAttribute PayrollPeriod period) {
        return payrollService.getPayrollRunByPeriod(period.getMonth(), period.getYear());
    }

    @GetMapping("/runs/{id}/download")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Download payroll run as CSV")
    public ResponseEntity<byte[]> downloadPayrollRun(
            @PathVariable @Min(1) Long id,
            @RequestParam(defaultValue = "csv") String format) {
        PayrollDownload download = payrollExportService.downloadPayrollRun(id, format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename() + "\"")
                .contentType(MediaType.parseMediaType(download.contentType()))
                .body(download.content());
    }
}
