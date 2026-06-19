package com.example.advanced.security;

import com.example.advanced.entity.AppUser;
import com.example.advanced.exception.ForbiddenAccessException;
import com.example.advanced.repository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Ensures employees can only access their own payslips and messages (ADMIN bypasses). */
@Component
public class AuthorizationService {

    private final AppUserRepository appUserRepository;

    public AuthorizationService(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public AuthenticatedUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ForbiddenAccessException("Authentication required");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof AuthenticatedUser user) {
            return user;
        }

        String username = authentication.getName();
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ForbiddenAccessException("User not found"));
        return new AuthenticatedUser(
                appUser.getId(),
                appUser.getUsername(),
                appUser.getPassword(),
                appUser.getRole(),
                appUser.getEmployee() != null ? appUser.getEmployee().getId() : null
        );
    }

    public void assertCanAccessEmployee(Long employeeId) {
        AuthenticatedUser user = getCurrentUser();
        if (user.isAdmin()) {
            return;
        }
        if (user.getEmployeeId() == null || !user.getEmployeeId().equals(employeeId)) {
            throw new ForbiddenAccessException("You can only access your own employee records");
        }
    }

    public void assertCanAccessPayslipEmployee(Long payslipEmployeeId) {
        assertCanAccessEmployee(payslipEmployeeId);
    }
}
