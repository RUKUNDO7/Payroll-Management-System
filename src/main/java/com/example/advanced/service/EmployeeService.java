package com.example.advanced.service;

import com.example.advanced.dto.*;
import com.example.advanced.entity.*;
import com.example.advanced.exception.BusinessRuleException;
import com.example.advanced.exception.DuplicateResourceException;
import com.example.advanced.exception.ResourceNotFoundException;
import com.example.advanced.mapper.EntityMapper;
import com.example.advanced.mapper.PageMapper;
import com.example.advanced.repository.EmployeeRepository;
import com.example.advanced.repository.EmploymentRepository;
import com.example.advanced.validation.DateValidationUtils;
import com.example.advanced.validation.RwandanDistrict;
import com.example.advanced.validation.ValidationConstants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmploymentRepository employmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository, EmploymentRepository employmentRepository) {
        this.employeeRepository = employeeRepository;
        this.employmentRepository = employmentRepository;
    }

    public EmployeeResponse create(EmployeeRequest request) {
        validateBusinessRules(request);
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee with email already exists: " + request.getEmail());
        }
        if (employmentRepository.existsByEmployeeId(request.getEmployment().getEmployeeId())) {
            throw new DuplicateResourceException("Employee ID already exists: " + request.getEmployment().getEmployeeId());
        }

        Employee employee = new Employee();
        mapEmployeeFields(employee, request);

        Employment employment = new Employment();
        mapEmploymentFields(employment, request.getEmployment());
        employee.setEmployment(employment);

        return EntityMapper.toEmployeeResponse(employeeRepository.save(employee));
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> findAll(Pageable pageable) {
        Page<Employee> page = employeeRepository.findAll(pageable);
        return PageMapper.toPageResponse(page, EntityMapper::toEmployeeResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse findById(Long id) {
        return EntityMapper.toEmployeeResponse(getEmployee(id));
    }

    public EmployeeResponse update(Long id, EmployeeRequest request) {
        validateBusinessRules(request);
        Employee employee = getEmployee(id);

        if (!employee.getEmail().equals(request.getEmail()) && employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee with email already exists: " + request.getEmail());
        }

        Employment employment = employee.getEmployment();
        if (employment == null) {
            employment = new Employment();
            employee.setEmployment(employment);
        }

        if (!employment.getEmployeeId().equals(request.getEmployment().getEmployeeId())
                && employmentRepository.existsByEmployeeId(request.getEmployment().getEmployeeId())) {
            throw new DuplicateResourceException("Employee ID already exists: " + request.getEmployment().getEmployeeId());
        }

        mapEmployeeFields(employee, request);
        mapEmploymentFields(employment, request.getEmployment());

        return EntityMapper.toEmployeeResponse(employeeRepository.save(employee));
    }

    public void delete(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
    }

    private void validateBusinessRules(EmployeeRequest request) {
        EmploymentRequest employment = request.getEmployment();
        DateValidationUtils.assertBirthBeforeJoining(
                request.getDateOfBirth(),
                employment.getJoiningDate(),
                ValidationConstants.MIN_WORKING_AGE);
        DateValidationUtils.assertMaximumPlausibleAge(
                request.getDateOfBirth(),
                ValidationConstants.MAX_PLAUSIBLE_AGE);
        DateValidationUtils.assertJoiningNotBeforeInstitution(
                employment.getJoiningDate(),
                ValidationConstants.INSTITUTION_FOUNDED_YEAR);

        if (employment.getStatus() == EmploymentStatus.ACTIVE
                && employment.getJoiningDate().isAfter(java.time.LocalDate.now())) {
            throw new BusinessRuleException("Active employees cannot have a future joining date");
        }
    }

    private Employee getEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private void mapEmployeeFields(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(request.getEmail().trim().toLowerCase());
        employee.setDistrict(RwandanDistrict.normalize(request.getDistrict()));
        employee.setMobile(request.getMobile().trim());
        employee.setDateOfBirth(request.getDateOfBirth());
    }

    private void mapEmploymentFields(Employment employment, EmploymentRequest request) {
        employment.setEmployeeId(request.getEmployeeId().trim().toUpperCase());
        employment.setDepartment(request.getDepartment().trim());
        employment.setPosition(request.getPosition().trim());
        employment.setSalary(request.getSalary());
        employment.setStatus(request.getStatus());
        employment.setJoiningDate(request.getJoiningDate());
    }
}
