package com.example.advanced.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Employee entity representing personal details.
 * Mapped to the "employees" table.
 * Satisfies Requirement 1 (Employee details design).
 */
@Entity
@Table(name = "employees")
public class Employee {

    /**
     * Requirement 1: Primary identifier of the employee.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * First name of the employee.
     */
    @Column(nullable = false)
    private String firstName;

    /**
     * Last name of the employee.
     */
    @Column(nullable = false)
    private String lastName;

    /**
     * Unique email address of the employee.
     */
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Residential district of the employee.
     */
    @Column(nullable = false)
    private String district;

    /**
     * Contact mobile number of the employee.
     */
    @Column(nullable = false)
    private String mobile;

    /**
     * Date of birth of the employee.
     */
    @Column(nullable = false)
    private java.time.LocalDate dateOfBirth;

    /**
     * Requirement 4: One-to-one relationship linking to the professional details.
     */
    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private Employment employment;

    /**
     * Requirement 4: One-to-many relationship linking to all payslips of the employee.
     */
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Payslip> payslips = new ArrayList<>();

    /**
     * Requirement 5: One-to-many relationship linking to messages sent to the employee.
     */
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PayrollMessage> messages = new ArrayList<>();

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

    /**
     * Requirement 1: Get full names (combination of first and last name).
     */
    @Transient
    public String getNames() {
        return firstName + " " + lastName;
    }

    /**
     * Requirement 1: Get base salary delegated from employment details.
     */
    @Transient
    public java.math.BigDecimal getBaseSalary() {
        return employment != null ? employment.getSalary() : null;
    }

    /**
     * Requirement 1: Get status delegated from employment status.
     */
    @Transient
    public EmploymentStatus getStatus() {
        return employment != null ? employment.getStatus() : null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Employment getEmployment() {
        return employment;
    }

    public void setEmployment(Employment employment) {
        this.employment = employment;
        if (employment != null) {
            employment.setEmployee(this);
        }
    }

    public List<Payslip> getPayslips() {
        return payslips;
    }

    public void setPayslips(List<Payslip> payslips) {
        this.payslips = payslips;
    }

    public List<PayrollMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<PayrollMessage> messages) {
        this.messages = messages;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
