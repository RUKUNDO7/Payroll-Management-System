package com.example.advanced.controller;

import com.example.advanced.dto.PageResponse;
import com.example.advanced.dto.PayslipResponse;
import com.example.advanced.service.PayrollService;
import com.example.advanced.validation.PayrollPeriod;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payslips")
@Tag(name = "Payslip Management")
@Validated
public class PayslipController {

    private final PayrollService payrollService;

    public PayslipController(PayrollService payrollService) {
        this.payrollService = payrollService;
    }

    /**
     * Requirement 14: GET Endpoint to retrieve individual payslip by ID.
     * Accessible by ADMIN and the EMPLOYEE owning the payslip.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get payslip by ID")
    public PayslipResponse getById(@PathVariable @Min(1) Long id) {
        return payrollService.getPayslip(id);
    }

    /**
     * Requirement 14: GET Endpoint to retrieve payslips of a specific employee (paginated).
     * Accessible by ADMIN and the EMPLOYEE.
     */
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get payslips for an employee (paginated, sortable)")
    public PageResponse<PayslipResponse> getByEmployee(
            @PathVariable @Min(1) Long employeeId,
            @PageableDefault(size = 12, sort = "year", direction = Sort.Direction.DESC) Pageable pageable) {
        return payrollService.getPayslipsByEmployee(employeeId, pageable);
    }

    @GetMapping("/employee/{employeeId}/period")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get payslip for an employee by month and year")
    public PayslipResponse getByEmployeeAndPeriod(
            @PathVariable @Min(1) Long employeeId,
            @Valid @ModelAttribute PayrollPeriod period) {
        return payrollService.getPayslipByEmployeeAndPeriod(employeeId, period.getMonth(), period.getYear());
    }
}
