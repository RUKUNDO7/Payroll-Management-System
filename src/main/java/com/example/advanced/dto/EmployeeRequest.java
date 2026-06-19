package com.example.advanced.dto;

import com.example.advanced.entity.EmploymentStatus;
import com.example.advanced.validation.ValidEmploymentDates;
import com.example.advanced.validation.ValidPersonName;
import com.example.advanced.validation.ValidRwandanDistrict;
import com.example.advanced.validation.ValidRwandanMobile;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@ValidEmploymentDates
public class EmployeeRequest {

    @NotBlank
    @Size(max = 50)
    @ValidPersonName
    private String firstName;

    @NotBlank
    @Size(max = 50)
    @ValidPersonName
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @ValidRwandanDistrict
    private String district;

    @NotBlank
    @ValidRwandanMobile
    private String mobile;

    @NotNull
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull
    @Valid
    private EmploymentRequest employment;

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

    public EmploymentRequest getEmployment() {
        return employment;
    }

    public void setEmployment(EmploymentRequest employment) {
        this.employment = employment;
    }
}
