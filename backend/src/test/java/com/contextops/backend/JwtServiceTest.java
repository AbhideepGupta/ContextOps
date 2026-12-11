
package com.contextops.backend;

import com.contextops.backend.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901".getBytes()
        );

        jwtService = new JwtService(secret, 1000);
    }

    @Test
    void generateToken_shouldReturnValidToken() {
        String token = jwtService.generateToken("test@example.com");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void extractEmail_shouldReturnCorrectEmail() {
        String token = jwtService.generateToken("test@example.com");

        String email = jwtService.extractEmail(token);

        assertEquals("test@example.com", email);
    }

    @Test
    void isTokenValid_shouldReturnFalseForExpiredToken()
            throws InterruptedException {

        String token = jwtService.generateToken("test@example.com");

        Thread.sleep(1500);

        assertFalse(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_shouldReturnFalseForInvalidToken() {
        String invalidToken = "this.is.not-a-valid-jwt";

        assertFalse(jwtService.isTokenValid(invalidToken));
    }
}
