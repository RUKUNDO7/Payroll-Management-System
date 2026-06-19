package com.example.advanced.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * PayrollMessage entity representing notifications sent to employees.
 * Maps to the "Message" entity described in Requirement 3.
 */
@Entity
@Table(name = "payroll_messages")
public class PayrollMessage {

    /**
     * Requirement 3: Primary identifier of the message.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Requirement 5: Many-to-One relationship linking the message to the Employee.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    /**
     * Requirement 5: One-to-One relationship linking the message to the Payslip.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payslip_id", unique = true)
    private Payslip payslip;

    /**
     * Requirement 3: Text content of the message.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    /**
     * The payroll month of the salary credit notification.
     */
    @Column(nullable = false)
    private Integer month;

    /**
     * The payroll year of the salary credit notification.
     */
    @Column(nullable = false)
    private Integer year;

    /**
     * Requirement 3: Date and time when the message was generated.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Requirement 3: Alias for message text to satisfy naming conventions.
     */
    @Transient
    public String getText() {
        return message;
    }

    /**
     * Requirement 3: Alias for createdAt timestamp to satisfy naming conventions.
     */
    @Transient
    public LocalDateTime getDateTime() {
        return createdAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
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

    public Payslip getPayslip() {
        return payslip;
    }

    public void setPayslip(Payslip payslip) {
        this.payslip = payslip;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
