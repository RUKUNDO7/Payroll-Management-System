package com.example.advanced.repository;

import com.example.advanced.entity.Employment;
import com.example.advanced.entity.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmploymentRepository extends JpaRepository<Employment, Long> {
    Optional<Employment> findByEmployeeId(String employeeId);
    boolean existsByEmployeeId(String employeeId);
    List<Employment> findByStatus(EmploymentStatus status);
}
