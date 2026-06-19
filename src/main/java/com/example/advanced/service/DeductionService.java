package com.example.advanced.service;

import com.example.advanced.dto.DeductionRequest;
import com.example.advanced.dto.DeductionResponse;
import com.example.advanced.dto.PageResponse;
import com.example.advanced.entity.Deduction;
import com.example.advanced.exception.DuplicateResourceException;
import com.example.advanced.exception.ResourceNotFoundException;
import com.example.advanced.mapper.EntityMapper;
import com.example.advanced.mapper.PageMapper;
import com.example.advanced.repository.DeductionRepository;
import com.example.advanced.validation.DeductionRulesValidator;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeductionService {

    private final DeductionRepository deductionRepository;
    private final DeductionRulesValidator deductionRulesValidator;

    public DeductionService(DeductionRepository deductionRepository, DeductionRulesValidator deductionRulesValidator) {
        this.deductionRepository = deductionRepository;
        this.deductionRulesValidator = deductionRulesValidator;
    }

    public DeductionResponse create(DeductionRequest request) {
        if (deductionRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Deduction already exists: " + request.getName());
        }
        Deduction saved = deductionRepository.save(mapToEntity(new Deduction(), request));
        validateActiveDeductionTotals();
        return EntityMapper.toDeductionResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<DeductionResponse> findAll(Pageable pageable) {
        return PageMapper.toPageResponse(
                deductionRepository.findAll(pageable),
                EntityMapper::toDeductionResponse);
    }

    @Transactional(readOnly = true)
    public DeductionResponse findById(Long id) {
        return EntityMapper.toDeductionResponse(getDeduction(id));
    }

    public DeductionResponse update(Long id, DeductionRequest request) {
        Deduction deduction = getDeduction(id);
        if (!deduction.getName().equalsIgnoreCase(request.getName())
                && deductionRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Deduction already exists: " + request.getName());
        }
        Deduction saved = deductionRepository.save(mapToEntity(deduction, request));
        validateActiveDeductionTotals();
        return EntityMapper.toDeductionResponse(saved);
    }

    public void delete(Long id) {
        if (!deductionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Deduction not found with id: " + id);
        }
        deductionRepository.deleteById(id);
        validateActiveDeductionTotals();
    }

    @Transactional(readOnly = true)
    public Map<String, Deduction> getActiveDeductionMap() {
        return deductionRepository.findByActiveTrue().stream()
                .collect(Collectors.toMap(d -> d.getName().toLowerCase(), Function.identity()));
    }

    @Transactional(readOnly = true)
    public void validateActiveDeductionTotalsForPayroll() {
        validateActiveDeductionTotals();
    }

    private void validateActiveDeductionTotals() {
        deductionRulesValidator.validateDeductionPercentages(deductionRepository.findByActiveTrue());
    }

    private Deduction getDeduction(Long id) {
        return deductionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Deduction not found with id: " + id));
    }

    private Deduction mapToEntity(Deduction deduction, DeductionRequest request) {
        deduction.setName(request.getName().trim());
        deduction.setPercentage(request.getPercentage());
        deduction.setCategory(request.getCategory());
        deduction.setActive(request.isActive());
        return deduction;
    }
}
