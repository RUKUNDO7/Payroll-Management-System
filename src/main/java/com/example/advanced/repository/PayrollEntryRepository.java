package com.example.advanced.repository;

import com.example.advanced.entity.PayrollEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollEntryRepository extends JpaRepository<PayrollEntry, Long> {
    List<PayrollEntry> findByPayrollRunId(Long payrollRunId);
    boolean existsByEmployeeIdAndMonthAndYear(Long employeeId, Integer month, Integer year);
}
