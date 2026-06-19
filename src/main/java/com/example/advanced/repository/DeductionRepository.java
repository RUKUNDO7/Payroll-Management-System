package com.example.advanced.repository;

import com.example.advanced.entity.Deduction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeductionRepository extends JpaRepository<Deduction, Long> {
    Optional<Deduction> findByNameIgnoreCase(String name);
    List<Deduction> findByActiveTrue();
    boolean existsByNameIgnoreCase(String name);
}
