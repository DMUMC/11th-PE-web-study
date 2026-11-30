package com.example.demo.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * 10주차: JWT_SECRET 환경변수가 없을 때 쓰는 서명 키 저장소.
 * 처음 뜬 서버가 랜덤 키를 만들어 DB에 저장하고, 이후 서버(컨테이너가 여러 개여도)는 같은 키를 읽는다.
 * 키를 사람이 손으로 옮기지 않아도 되고, 재시작해도 이미 발급한 토큰이 그대로 유효하다.
 */
@Component
public class JwtSecretStore {

    private static final String KEY_NAME = "jwt";

    private final JdbcTemplate jdbcTemplate;

    public JwtSecretStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String loadOrCreate() {
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS app_secret (
                    name VARCHAR(50) PRIMARY KEY,
                    secret_value VARCHAR(200) NOT NULL
                )""");
        // 여러 서버가 동시에 떠도 먼저 넣은 값 하나만 남는다 (PostgreSQL)
        jdbcTemplate.update(
                "INSERT INTO app_secret (name, secret_value) VALUES (?, ?) ON CONFLICT (name) DO NOTHING",
                KEY_NAME, newSecret());
        return jdbcTemplate.queryForObject(
                "SELECT secret_value FROM app_secret WHERE name = ?", String.class, KEY_NAME);
    }

    private String newSecret() {
        byte[] bytes = new byte[48]; // HS256은 32바이트 이상 필요
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
