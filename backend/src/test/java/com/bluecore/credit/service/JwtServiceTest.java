package com.bluecore.credit.service;

import com.bluecore.credit.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests unitarios de generacion y validacion de JWT.
 */
class JwtServiceTest {

    private static final String SECRET =
            "Ym91ZS1jb3JlLWNyZWRpdC1zZWNyZXQta2V5LXN1cGVyLXNlZ3VyYS0yMDI2LWRlbW8=";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3_600_000L);
    }

    @Test
    void generatedToken_shouldBeValidForSameUser() {
        String token = jwtService.generateToken("admin");

        assertThat(jwtService.extractUsername(token)).isEqualTo("admin");
        assertThat(jwtService.isTokenValid(token, "admin")).isTrue();
    }

    @Test
    void token_shouldBeInvalidForDifferentUser() {
        String token = jwtService.generateToken("admin");

        assertThat(jwtService.isTokenValid(token, "otro")).isFalse();
    }

    @Test
    void malformedToken_shouldBeInvalid() {
        assertThat(jwtService.isTokenValid("no-es-un-token", "admin")).isFalse();
    }
}
