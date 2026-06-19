package com.example.advanced.dto;

import com.example.advanced.entity.EmploymentStatus;
import com.example.advanced.validation.ValidationConstants;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmploymentRequest {

    @NotBlank
    @Size(max = 50)
    @Pattern(regexp = ValidationConstants.EMPLOYEE_CODE_PATTERN,
            message = "Employee ID must be alphanumeric (e.g. EMP001)")
    private String employeeId;

    @NotBlank
    @Size(max = 150)
    private String department;

    @NotBlank
    @Size(max = 150)
    private String position;

    @NotNull
    @Positive(message = "Base salary must be greater than zero")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal salary;

    @NotNull
    private EmploymentStatus status;

    @NotNull
    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public EmploymentStatus getStatus() {
        return status;
    }

    public void setStatus(EmploymentStatus status) {
        this.status = status;
    }

    public LocalDate getJoiningDate() {
        return joiningDate;
    }

    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }
}
