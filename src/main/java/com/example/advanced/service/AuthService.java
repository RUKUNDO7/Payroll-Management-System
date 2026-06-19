package com.example.advanced.service;

import com.example.advanced.dto.AuthResponse;
import com.example.advanced.dto.LoginRequest;
import com.example.advanced.exception.InvalidCredentialsException;
import com.example.advanced.security.AuthenticatedUser;
import com.example.advanced.security.CustomUserDetailsService;
import com.example.advanced.security.JwtService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final CustomUserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        AuthenticatedUser user;
        try {
            user = (AuthenticatedUser) userDetailsService.loadUserByUsername(request.getUsername().trim());
        } catch (UsernameNotFoundException ex) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtService.generateToken(user);

        AuthResponse response = new AuthResponse();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpirationSeconds());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole());
        response.setEmployeeId(user.getEmployeeId());
        return response;
    }
}
