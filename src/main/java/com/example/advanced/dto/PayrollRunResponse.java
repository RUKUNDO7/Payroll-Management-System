package com.example.advanced.dto;

import com.example.advanced.entity.PayrollRunStatus;

import java.time.LocalDateTime;
import java.util.List;

public class PayrollRunResponse {

    private Long id;
    private Integer month;
    private Integer year;
    private PayrollRunStatus status;
    private int employeeCount;
    private List<PayrollEntryResponse> entries;
    private List<PayslipResponse> payslips;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public PayrollRunStatus getStatus() {
        return status;
    }

    public void setStatus(PayrollRunStatus status) {
        this.status = status;
    }

    public int getEmployeeCount() {
        return employeeCount;
    }

    public void setEmployeeCount(int employeeCount) {
        this.employeeCount = employeeCount;
    }

    public List<PayrollEntryResponse> getEntries() {
        return entries;
    }

    public void setEntries(List<PayrollEntryResponse> entries) {
        this.entries = entries;
    }

    public List<PayslipResponse> getPayslips() {
        return payslips;
    }

    public void setPayslips(List<PayslipResponse> payslips) {
        this.payslips = payslips;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
