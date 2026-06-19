package com.example.advanced.repository;

import com.example.advanced.entity.PayrollRun;
import com.example.advanced.entity.PayrollRunStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PayrollRunRepository extends JpaRepository<PayrollRun, Long> {
    Optional<PayrollRun> findByMonthAndYear(Integer month, Integer year);
    boolean existsByMonthAndYear(Integer month, Integer year);
    List<PayrollRun> findByStatusAndCreatedAtBefore(PayrollRunStatus status, LocalDateTime createdAt);
    Page<PayrollRun> findByStatus(PayrollRunStatus status, Pageable pageable);
}
