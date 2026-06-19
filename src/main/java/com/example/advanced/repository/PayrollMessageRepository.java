package com.example.advanced.repository;

import com.example.advanced.entity.PayrollMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollMessageRepository extends JpaRepository<PayrollMessage, Long> {
    List<PayrollMessage> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
    Page<PayrollMessage> findByEmployeeId(Long employeeId, Pageable pageable);
}
