package com.example.advanced.service;

import com.example.advanced.dto.PageResponse;
import com.example.advanced.dto.PayrollMessageResponse;
import com.example.advanced.mapper.EntityMapper;
import com.example.advanced.mapper.PageMapper;
import com.example.advanced.repository.PayrollMessageRepository;
import com.example.advanced.security.AuthorizationService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PayrollMessageService {

    private final PayrollMessageRepository payrollMessageRepository;
    private final AuthorizationService authorizationService;

    public PayrollMessageService(
            PayrollMessageRepository payrollMessageRepository,
            AuthorizationService authorizationService) {
        this.payrollMessageRepository = payrollMessageRepository;
        this.authorizationService = authorizationService;
    }

    public PageResponse<PayrollMessageResponse> getMessagesByEmployee(Long employeeId, Pageable pageable) {
        authorizationService.assertCanAccessEmployee(employeeId);
        return PageMapper.toPageResponse(
                payrollMessageRepository.findByEmployeeId(employeeId, pageable),
                EntityMapper::toMessageResponse);
    }
}
