package com.example.advanced.controller;

import com.example.advanced.dto.PageResponse;
import com.example.advanced.dto.PayrollMessageResponse;
import com.example.advanced.service.PayrollMessageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Payroll Messages")
@Validated
public class PayrollMessageController {

    private final PayrollMessageService payrollMessageService;

    public PayrollMessageController(PayrollMessageService payrollMessageService) {
        this.payrollMessageService = payrollMessageService;
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get salary credit messages for an employee (paginated, sortable)")
    public PageResponse<PayrollMessageResponse> getByEmployee(
            @PathVariable @Min(1) Long employeeId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return payrollMessageService.getMessagesByEmployee(employeeId, pageable);
    }
}
