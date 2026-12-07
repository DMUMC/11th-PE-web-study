package com.umc.movie;

import com.umc.movie.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import static org.junit.jupiter.api.Assertions.*;

class DeploymentConfigTests {
    private MockEnvironment production() {
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");
        return env;
    }

    @Test
    void productionRejectsEmptySigningKey() {
        assertThrows(IllegalArgumentException.class, () -> new JwtUtil("", 3600L, production()));
    }

    @Test
    void productionRejectsWeakSigningKey() {
        assertThrows(io.jsonwebtoken.security.WeakKeyException.class,
                () -> new JwtUtil("short-key", 3600L, production()));
    }

    @Test
    void fixedProductionKeyKeepsTokensValidAfterRestart() {
        String key = "deployment-test-only-key-more-than-32-bytes";
        String token = new JwtUtil(key, 3600L, production()).createAccessToken(42L, "test@example.com");
        assertEquals(42L, new JwtUtil(key, 3600L, production()).getMemberId(token));
    }
}
