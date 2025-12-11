package com.exobytecore.ping.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    JwtService jwtService;

    private final String username = "testuser";
    private final Map<String, Object> claims = Map.of("role", "USER");
    private final int refreshTokenValidity = 7200;

    @BeforeEach
    void setUp() throws Exception {
        jwtService = new JwtService();
        String secret = "f47074019f63ba22d2416f51f0f9987af9b32ce6b26ed0b18b2197e39a012b5d"; // should be long enough for HS256
        int accessTokenValidity = 3600;

        setField(jwtService, "jwtSecret", secret);
        setField(jwtService, "accessTokenValiditySeconds", accessTokenValidity);
        setField(jwtService, "refreshTokenValiditySeconds", refreshTokenValidity);
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void expect_generate_access_token_to_succeed() {
        String token = jwtService.generateAccessToken(username, claims);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void expect_generate_refresh_token_to_succeed() {
        String token = jwtService.generateRefreshToken(username);
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void expect_validate_token_to_succeed() {
        String token = jwtService.generateAccessToken(username, claims);
        var claimsResult = jwtService.validateToken(token);
        assertNotNull(claimsResult);
        assertEquals(username, claimsResult.getSubject());
    }

    @Test
    void expect_validate_token_to_fail() {
        String token = "invalid-token";
        var claimsResult = jwtService.validateToken(token);
        assertNull(claimsResult);
    }

    @Test
    void expect_refresh_token_validity_to_be_correct() {
        long validity = jwtService.getRefreshTokenValiditySeconds();
        assertEquals(refreshTokenValidity, validity);
    }
}