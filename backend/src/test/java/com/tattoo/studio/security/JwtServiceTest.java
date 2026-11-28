package com.tattoo.studio.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tattoo.studio.entity.Role;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "test-secret-key-that-is-at-least-32-bytes-long",
            3600);

    @Test
    void generatesAndParsesValidToken() {
        UserPrincipal principal = new UserPrincipal(
                42L,
                "client@example.com",
                "hashed-password",
                Role.USER,
                true);

        String token = jwtService.generateToken(principal);

        assertThat(token).isNotBlank();
        assertThat(jwtService.parseClaims(token).getSubject())
                .isEqualTo("client@example.com");
        assertThat(jwtService.parseClaims(token).get("userId", Long.class))
                .isEqualTo(42L);
    }

    @Test
    void rejectsInvalidToken() {
        assertThatThrownBy(() -> jwtService.parseClaims("invalid.jwt.token"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsShortSigningSecret() {
        assertThatThrownBy(() -> new JwtService("short", 3600))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32");
    }
}
