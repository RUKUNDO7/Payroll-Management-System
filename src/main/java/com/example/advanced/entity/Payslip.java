package com.example.advanced.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Payslip entity representing computed payroll payouts.
 * Mapped to the "payslips" table.
 * Satisfies Requirement 2 (Payslip attributes and calculations).
 */
@Entity
@Table(name = "payslips", uniqueConstraints = {
        @UniqueConstraint(name = "uk_payslip_employee_period", columnNames = {"employee_id", "month", "year"})
})
public class Payslip {

    /**
     * Unique identifier of the payslip.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Requirement 4: The employee associated with this payslip (Many-to-One).
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Professional details snapshot for this payslip.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employment_id", nullable = false)
    private Employment employment;

    /**
     * Code identifying the employee.
     */
    @Column(name = "employee_code", nullable = false, length = 50)
    private String employeeCode;

    /**
     * Full name of the employee.
     */
    @Column(name = "employee_name", nullable = false)
    private String employeeName;

    /**
     * The base salary on which payroll calculations were made.
     */
    @Column(name = "base_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal baseSalary;

    /**
     * The 14% House Allowance computed from base salary.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal house;

    /**
     * The 14% Transport Allowance computed from base salary.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal transport;

    /**
     * Requirement 2: Calculated Gross Salary (Base Salary + Allowances).
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal gross;

    /**
     * 30% Employee Tax deduction computed from base salary.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal tax;

    /**
     * 6% Pension deduction computed from base salary.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal pension;

    /**
     * 5% Medical Insurance deduction computed from base salary.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal medical;

    /**
     * Other deductions (e.g. 4% or 5%) computed from base salary.
     */
    @Column(name = "other_deduction", nullable = false, precision = 15, scale = 2)
    private BigDecimal other;

    /**
     * Requirement 2: Calculated Net Salary (Gross Salary - Deductions).
     */
    @Column(name = "net_salary", nullable = false, precision = 15, scale = 2)
    private BigDecimal netSalary;

    /**
     * The processing status of this payslip (e.g. PENDING, PAID).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PayslipStatus status;

    /**
     * Requirement 2: The payroll month for which this payslip was processed.
     */
    @Column(nullable = false)
    private Integer month;

    /**
     * Requirement 2: The payroll year for which this payslip was processed.
     */
    @Column(nullable = false)
    private Integer year;

    /**
     * The payroll run batch this payslip is part of.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_run_id")
    private PayrollRun payrollRun;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public Employment getEmployment() {
        return employment;
    }

    public void setEmployment(Employment employment) {
        this.employment = employment;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(BigDecimal baseSalary) {
        this.baseSalary = baseSalary;
    }

    public BigDecimal getHouse() {
        return house;
    }

    public void setHouse(BigDecimal house) {
        this.house = house;
    }

    public BigDecimal getTransport() {
        return transport;
    }

    public void setTransport(BigDecimal transport) {
        this.transport = transport;
    }

    public BigDecimal getGross() {
        return gross;
    }

    public void setGross(BigDecimal gross) {
        this.gross = gross;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public void setTax(BigDecimal tax) {
        this.tax = tax;
    }

    public BigDecimal getPension() {
        return pension;
    }

    public void setPension(BigDecimal pension) {
        this.pension = pension;
    }

    public BigDecimal getMedical() {
        return medical;
    }

    public void setMedical(BigDecimal medical) {
        this.medical = medical;
    }

    public BigDecimal getOther() {
        return other;
    }

    public void setOther(BigDecimal other) {
        this.other = other;
    }

    public BigDecimal getNetSalary() {
        return netSalary;
    }

    public void setNetSalary(BigDecimal netSalary) {
        this.netSalary = netSalary;
    }

    public PayslipStatus getStatus() {
        return status;
    }

    public void setStatus(PayslipStatus status) {
        this.status = status;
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

    public PayrollRun getPayrollRun() {
        return payrollRun;
    }

    public void setPayrollRun(PayrollRun payrollRun) {
        this.payrollRun = payrollRun;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
