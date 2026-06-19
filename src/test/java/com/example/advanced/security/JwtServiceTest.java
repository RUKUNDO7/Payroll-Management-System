package com.example.advanced.security;

import com.example.advanced.entity.AppUser;
import com.example.advanced.entity.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("TestJwtSecretKeyMustBeAtLeast256BitsLongForHS256AlgorithmTesting!!");
        properties.setExpirationMs(3_600_000);
        jwtService = new JwtService(properties);
    }

    @Test
    void generatesAndValidatesToken() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "admin", "hash", UserRole.ADMIN, null);

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("admin", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void rejectsTamperedToken() {
        AuthenticatedUser user = new AuthenticatedUser(1L, "admin", "hash", UserRole.ADMIN, null);
        String token = jwtService.generateToken(user);

        AuthenticatedUser otherUser = new AuthenticatedUser(2L, "other", "hash", UserRole.EMPLOYEE, 5L);
        assertFalse(jwtService.isTokenValid(token, otherUser));
    }
}
