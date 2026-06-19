package com.example.advanced.service;

import com.example.advanced.dto.PageResponse;
import com.example.advanced.dto.PayrollGenerateRequest;
import com.example.advanced.dto.PayrollRunResponse;
import com.example.advanced.dto.PayrollRunSummaryResponse;
import com.example.advanced.dto.PayslipResponse;
import com.example.advanced.entity.*;
import com.example.advanced.exception.BusinessRuleException;
import com.example.advanced.exception.DuplicateResourceException;
import com.example.advanced.exception.ResourceNotFoundException;
import com.example.advanced.mapper.EntityMapper;
import com.example.advanced.mapper.PageMapper;
import com.example.advanced.repository.EmploymentRepository;
import com.example.advanced.repository.PayrollEntryRepository;
import com.example.advanced.repository.PayrollRunRepository;
import com.example.advanced.repository.PayslipRepository;
import com.example.advanced.security.AuthorizationService;
import com.example.advanced.validation.DateValidationUtils;
import com.example.advanced.validation.DeductionRulesValidator;
import com.example.advanced.validation.ValidationConstants;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/** Orchestrates payroll generation (staging) and approval (final payslips via DB procedure). */
@Service
@Transactional
public class PayrollService {

    private final PayrollRunRepository payrollRunRepository;
    private final PayrollEntryRepository payrollEntryRepository;
    private final PayslipRepository payslipRepository;
    private final EmploymentRepository employmentRepository;
    private final DeductionService deductionService;
    private final DeductionRulesValidator deductionRulesValidator;
    private final PayrollCalculator payrollCalculator;
    private final AuthorizationService authorizationService;
    private final EntityManager entityManager;

    @Value("${payroll.institution}")
    private String institution;

    public PayrollService(
            PayrollRunRepository payrollRunRepository,
            PayrollEntryRepository payrollEntryRepository,
            PayslipRepository payslipRepository,
            EmploymentRepository employmentRepository,
            DeductionService deductionService,
            DeductionRulesValidator deductionRulesValidator,
            PayrollCalculator payrollCalculator,
            AuthorizationService authorizationService,
            EntityManager entityManager) {
        this.payrollRunRepository = payrollRunRepository;
        this.payrollEntryRepository = payrollEntryRepository;
        this.payslipRepository = payslipRepository;
        this.employmentRepository = employmentRepository;
        this.deductionService = deductionService;
        this.deductionRulesValidator = deductionRulesValidator;
        this.payrollCalculator = payrollCalculator;
        this.authorizationService = authorizationService;
        this.entityManager = entityManager;
    }

    /**
     * Stage computed payroll for all ACTIVE employees; does not create payslips yet.
     * Satisfies Requirement 10 (Prevent Duplicate Payroll) and Requirement 11 (Only Active Employees).
     */
    public PayrollRunResponse generatePayroll(PayrollGenerateRequest request) {
        validatePayrollPeriod(request.getMonth(), request.getYear());

        // Requirement 10: Prevent duplicate payroll generation for the same period.
        if (payrollRunRepository.existsByMonthAndYear(request.getMonth(), request.getYear())) {
            throw new DuplicateResourceException(
                    "Payroll already generated for " + request.getMonth() + "/" + request.getYear());
        }

        // Requirement 11: Retrieve only employees whose status is ACTIVE.
        List<Employment> activeEmployments = employmentRepository.findByStatus(EmploymentStatus.ACTIVE);
        if (activeEmployments.isEmpty()) {
            throw new BusinessRuleException("No active employees found for payroll generation");
        }

        Map<String, Deduction> deductions = deductionService.getActiveDeductionMap();
        deductionService.validateActiveDeductionTotalsForPayroll();

        PayrollRun payrollRun = new PayrollRun();
        payrollRun.setMonth(request.getMonth());
        payrollRun.setYear(request.getYear());
        payrollRun.setStatus(PayrollRunStatus.GENERATED);
        payrollRun = payrollRunRepository.save(payrollRun);

        for (Employment employment : activeEmployments) {
            validateEmploymentEligibleForPayroll(employment);

            Employee employee = employment.getEmployee();
            
            // Requirement 10: Prevent duplicate payroll entry for the same employee in the same period.
            if (payrollEntryRepository.existsByEmployeeIdAndMonthAndYear(
                    employee.getId(), request.getMonth(), request.getYear())) {
                throw new DuplicateResourceException(
                        "Payroll entry already exists for employee " + employment.getEmployeeId()
                                + " in " + request.getMonth() + "/" + request.getYear());
            }

            // Requirement 10: Prevent duplicate payslip for the same employee in the same period.
            if (payslipRepository.existsByEmployeeIdAndMonthAndYear(
                    employee.getId(), request.getMonth(), request.getYear())) {
                throw new DuplicateResourceException(
                        "Payslip already exists for employee " + employment.getEmployeeId()
                                + " in " + request.getMonth() + "/" + request.getYear());
            }

            PayrollCalculator.PayrollComputation computation =
                    payrollCalculator.compute(employment.getSalary(), deductions);

            deductionRulesValidator.validateDeductionsDoNotExceedGross(
                    computation.baseSalary(),
                    computation.gross(),
                    computation.totalDeductions());

            PayrollEntry entry = new PayrollEntry();
            entry.setPayrollRun(payrollRun);
            entry.setEmployee(employee);
            entry.setEmployment(employment);
            entry.setEmployeeCode(employment.getEmployeeId());
            entry.setEmployeeName(employee.getFirstName() + " " + employee.getLastName());
            entry.setBaseSalary(computation.baseSalary());
            entry.setHouse(computation.house());
            entry.setTransport(computation.transport());
            entry.setGross(computation.gross());
            entry.setTax(computation.tax());
            entry.setPension(computation.pension());
            entry.setMedical(computation.medical());
            entry.setOther(computation.other());
            entry.setNetSalary(computation.netSalary());
            entry.setMonth(request.getMonth());
            entry.setYear(request.getYear());
            payrollRun.getEntries().add(entry);
        }

        payrollRun = payrollRunRepository.save(payrollRun);
        return toPayrollRunResponse(payrollRun);
    }

    /**
     * Calls PostgreSQL approve_payroll procedure: inserts payslips and fires notification trigger.
     * Satisfies Requirement 12 (Payslip status update to PAID via insert trigger).
     */
    public PayrollRunResponse approvePayroll(Long payrollRunId) {
        PayrollRun payrollRun = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll run not found with id: " + payrollRunId));

        if (payrollRun.getStatus() == PayrollRunStatus.APPROVED) {
            throw new BusinessRuleException("Payroll run already approved for "
                    + payrollRun.getMonth() + "/" + payrollRun.getYear());
        }

        List<PayrollEntry> entries = payrollEntryRepository.findByPayrollRunId(payrollRunId);
        if (entries.isEmpty()) {
            throw new BusinessRuleException("Cannot approve payroll run with no entries");
        }

        // Call the database procedure. The procedure handles copying entries to payslips,
        // and database triggers automatically handle generating messages and updating status to PAID.
        entityManager.createNativeQuery("CALL approve_payroll(:runId, :institution)")
                .setParameter("runId", payrollRunId)
                .setParameter("institution", institution)
                .executeUpdate();

        // Clear persistence context so we reload post-trigger state from the DB
        entityManager.flush();
        entityManager.clear();

        PayrollRun approvedRun = payrollRunRepository.findById(payrollRunId)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll run not found after approval"));
        return toPayrollRunResponse(approvedRun);
    }

    @Transactional(readOnly = true)
    public PayrollRunResponse getPayrollRun(Long id) {
        return toPayrollRunResponse(getPayrollRunEntity(id));
    }

    @Transactional(readOnly = true)
    public PayrollRunResponse getPayrollRunByPeriod(Integer month, Integer year) {
        validatePayrollPeriod(month, year);
        PayrollRun payrollRun = payrollRunRepository.findByMonthAndYear(month, year)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payroll run not found for " + month + "/" + year));
        return toPayrollRunResponse(payrollRun);
    }

    @Transactional(readOnly = true)
    public PageResponse<PayrollRunSummaryResponse> findAllPayrollRuns(Pageable pageable) {
        return PageMapper.toPageResponse(
                payrollRunRepository.findAll(pageable),
                EntityMapper::toPayrollRunSummaryResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<PayslipResponse> getPayslipsByEmployee(Long employeeId, Pageable pageable) {
        authorizationService.assertCanAccessEmployee(employeeId);
        return PageMapper.toPageResponse(
                payslipRepository.findByEmployeeId(employeeId, pageable),
                EntityMapper::toPayslipResponse);
    }

    @Transactional(readOnly = true)
    public PayslipResponse getPayslip(Long id) {
        Payslip payslip = getPayslipEntity(id);
        authorizationService.assertCanAccessPayslipEmployee(payslip.getEmployee().getId());
        return EntityMapper.toPayslipResponse(payslip);
    }

    @Transactional(readOnly = true)
    public PayslipResponse getPayslipByEmployeeAndPeriod(Long employeeId, Integer month, Integer year) {
        validatePayrollPeriod(month, year);
        authorizationService.assertCanAccessEmployee(employeeId);
        return payslipRepository.findByEmployeeIdAndMonthAndYear(employeeId, month, year)
                .map(EntityMapper::toPayslipResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payslip not found for employee " + employeeId + " in " + month + "/" + year));
    }

    private void validatePayrollPeriod(Integer month, Integer year) {
        if (month == null || year == null) {
            throw new BusinessRuleException("Month and year are required");
        }
        if (month < 1 || month > 12) {
            throw new BusinessRuleException("Month must be between 1 and 12");
        }
        DateValidationUtils.assertValidPayrollYear(
                year,
                ValidationConstants.MIN_PAYROLL_YEAR,
                ValidationConstants.MAX_PAYROLL_YEAR_OFFSET);
        DateValidationUtils.assertPayrollPeriodNotInFuture(month, year);
    }

    private void validateEmploymentEligibleForPayroll(Employment employment) {
        if (employment.getStatus() != EmploymentStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Employee " + employment.getEmployeeId() + " is not active and cannot be included in payroll");
        }
        if (employment.getEmployee() == null) {
            throw new BusinessRuleException(
                    "Employee record missing for employment " + employment.getEmployeeId());
        }
        if (employment.getSalary() == null || employment.getSalary().signum() <= 0) {
            throw new BusinessRuleException(
                    "Employee " + employment.getEmployeeId() + " must have a positive base salary");
        }
    }

    private PayrollRun getPayrollRunEntity(Long id) {
        return payrollRunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payroll run not found with id: " + id));
    }

    private Payslip getPayslipEntity(Long id) {
        return payslipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payslip not found with id: " + id));
    }

    private PayrollRunResponse toPayrollRunResponse(PayrollRun payrollRun) {
        PayrollRunResponse response = new PayrollRunResponse();
        response.setId(payrollRun.getId());
        response.setMonth(payrollRun.getMonth());
        response.setYear(payrollRun.getYear());
        response.setStatus(payrollRun.getStatus());
        response.setCreatedAt(payrollRun.getCreatedAt());

        List<PayrollEntry> entries = payrollEntryRepository.findByPayrollRunId(payrollRun.getId());
        response.setEntries(entries.stream().map(EntityMapper::toPayrollEntryResponse).toList());
        response.setEmployeeCount(entries.size());

        List<PayslipResponse> payslips = payslipRepository.findByPayrollRunId(payrollRun.getId()).stream()
                .map(EntityMapper::toPayslipResponse)
                .toList();
        response.setPayslips(payslips);
        return response;
    }
}
