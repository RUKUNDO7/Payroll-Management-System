package com.example.advanced.mapper;

import com.example.advanced.dto.*;
import com.example.advanced.entity.*;

public final class EntityMapper {

    private EntityMapper() {
    }

    public static EmployeeResponse toEmployeeResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setDistrict(employee.getDistrict());
        response.setMobile(employee.getMobile());
        response.setDateOfBirth(employee.getDateOfBirth());
        response.setCreatedAt(employee.getCreatedAt());
        response.setUpdatedAt(employee.getUpdatedAt());
        if (employee.getEmployment() != null) {
            response.setEmployment(toEmploymentResponse(employee.getEmployment()));
        }
        return response;
    }

    public static EmploymentResponse toEmploymentResponse(Employment employment) {
        EmploymentResponse response = new EmploymentResponse();
        response.setId(employment.getId());
        response.setEmployeeId(employment.getEmployeeId());
        response.setDepartment(employment.getDepartment());
        response.setPosition(employment.getPosition());
        response.setSalary(employment.getSalary());
        response.setStatus(employment.getStatus());
        response.setJoiningDate(employment.getJoiningDate());
        response.setCreatedAt(employment.getCreatedAt());
        response.setUpdatedAt(employment.getUpdatedAt());
        return response;
    }

    public static DeductionResponse toDeductionResponse(Deduction deduction) {
        DeductionResponse response = new DeductionResponse();
        response.setId(deduction.getId());
        response.setName(deduction.getName());
        response.setPercentage(deduction.getPercentage());
        response.setCategory(deduction.getCategory());
        response.setActive(deduction.isActive());
        response.setCreatedAt(deduction.getCreatedAt());
        response.setUpdatedAt(deduction.getUpdatedAt());
        return response;
    }

    public static PayslipResponse toPayslipResponse(Payslip payslip) {
        PayslipResponse response = new PayslipResponse();
        response.setId(payslip.getId());
        response.setEmpId(payslip.getEmployeeCode());
        response.setName(payslip.getEmployeeName());
        response.setBase(payslip.getBaseSalary());
        response.setHouse(payslip.getHouse());
        response.setTransport(payslip.getTransport());
        response.setGross(payslip.getGross());
        response.setTax(payslip.getTax());
        response.setPension(payslip.getPension());
        response.setMedical(payslip.getMedical());
        response.setOther(payslip.getOther());
        response.setNetSalary(payslip.getNetSalary());
        response.setStatus(payslip.getStatus());
        response.setMonth(payslip.getMonth());
        response.setYear(payslip.getYear());
        response.setCreatedAt(payslip.getCreatedAt());
        return response;
    }

    public static PayrollEntryResponse toPayrollEntryResponse(PayrollEntry entry) {
        PayrollEntryResponse response = new PayrollEntryResponse();
        response.setId(entry.getId());
        response.setEmpId(entry.getEmployeeCode());
        response.setName(entry.getEmployeeName());
        response.setBase(entry.getBaseSalary());
        response.setHouse(entry.getHouse());
        response.setTransport(entry.getTransport());
        response.setGross(entry.getGross());
        response.setTax(entry.getTax());
        response.setPension(entry.getPension());
        response.setMedical(entry.getMedical());
        response.setOther(entry.getOther());
        response.setNetSalary(entry.getNetSalary());
        response.setMonth(entry.getMonth());
        response.setYear(entry.getYear());
        response.setCreatedAt(entry.getCreatedAt());
        return response;
    }

    public static PayrollMessageResponse toMessageResponse(PayrollMessage message) {
        PayrollMessageResponse response = new PayrollMessageResponse();
        response.setId(message.getId());
        response.setEmployeeId(message.getEmployee().getId());
        if (message.getPayslip() != null) {
            response.setPayslipId(message.getPayslip().getId());
        }
        response.setMessage(message.getMessage());
        response.setMonth(message.getMonth());
        response.setYear(message.getYear());
        response.setCreatedAt(message.getCreatedAt());
        return response;
    }

    public static PayrollRunSummaryResponse toPayrollRunSummaryResponse(PayrollRun payrollRun) {
        PayrollRunSummaryResponse response = new PayrollRunSummaryResponse();
        response.setId(payrollRun.getId());
        response.setMonth(payrollRun.getMonth());
        response.setYear(payrollRun.getYear());
        response.setStatus(payrollRun.getStatus());
        response.setCreatedAt(payrollRun.getCreatedAt());
        response.setUpdatedAt(payrollRun.getUpdatedAt());
        return response;
    }
}
