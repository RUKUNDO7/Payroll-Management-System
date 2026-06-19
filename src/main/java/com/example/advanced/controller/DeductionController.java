package com.example.advanced.controller;

import com.example.advanced.dto.DeductionRequest;
import com.example.advanced.dto.DeductionResponse;
import com.example.advanced.dto.PageResponse;
import com.example.advanced.service.DeductionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deductions")
@Tag(name = "Deductions and Taxes Management")
public class DeductionController {

    private final DeductionService deductionService;

    public DeductionController(DeductionService deductionService) {
        this.deductionService = deductionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a deduction or allowance configuration")
    public DeductionResponse create(@Valid @RequestBody DeductionRequest request) {
        return deductionService.create(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "List deduction configurations (paginated, sortable)")
    public PageResponse<DeductionResponse> findAll(
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return deductionService.findAll(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(summary = "Get deduction configuration by ID")
    public DeductionResponse findById(@PathVariable Long id) {
        return deductionService.findById(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update deduction configuration")
    public DeductionResponse update(@PathVariable Long id, @Valid @RequestBody DeductionRequest request) {
        return deductionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete deduction configuration")
    public void delete(@PathVariable Long id) {
        deductionService.delete(id);
    }
}
