package com.example.wheretogobackend.service;

import com.example.wheretogobackend.dto.LoginResponse;
import com.example.wheretogobackend.mysql.entity.UserEntity;
import com.example.wheretogobackend.mysql.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final int TOKEN_BYTES = 32;

    private final SecureRandom random = new SecureRandom();

    private final JdbcTemplate jdbcTemplate;

    private final JwtService jwtService;

    private final UserRepository userRepository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private record Session(
            String sessionId,
            Long userId,
            long expiresAt,
            boolean revoked,
            boolean used
    ) {
    }

    // Создание новой пользовательской сессии
    @Transactional
    public LoginResponse createSession(UserEntity user) {

        String sessionId = UUID.randomUUID().toString();

        long expiresAt = Instant.now()
                .plusSeconds(refreshExpiration)
                .getEpochSecond();

        jdbcTemplate.update("""
                INSERT INTO refresh_sessions
                    (session_id, id_user, expires_at, revoked)
                VALUES (?, ?, ?, FALSE)
                """,
                sessionId,
                user.getIdUser(),
                expiresAt
        );

        return issueTokens(user, sessionId);
    }

    // Обновление пары токенов
    @Transactional
    public Optional<LoginResponse> refresh(String refreshToken) {

        String hash = hashToken(refreshToken);

        var sessions = jdbcTemplate.query("""
                SELECT s.session_id, s.id_user,
                       s.expires_at, s.revoked, t.used
                FROM refresh_sessions s
                JOIN refresh_tokens t
                    ON s.session_id = t.session_id
                WHERE t.token_hash = ?
                FOR UPDATE
                """,
                (rs, rowNum) -> new Session(
                        rs.getString("session_id"),
                        rs.getLong("id_user"),
                        rs.getLong("expires_at"),
                        rs.getBoolean("revoked"),
                        rs.getBoolean("used")
                ),
                hash
        );

        if (sessions.isEmpty()) {
            return Optional.empty();
        }

        Session session = sessions.getFirst();

        if (session.revoked()
                || session.expiresAt() <= Instant.now().getEpochSecond()) {
            return Optional.empty();
        }

        // Повторное использование уже обновлённого токена
        if (session.used()) {
            revokeSession(session.sessionId());
            return Optional.empty();
        }

        var user = userRepository.findById(session.userId());

        if (user.isEmpty()) {
            revokeSession(session.sessionId());
            return Optional.empty();
        }

        jdbcTemplate.update("""
                UPDATE refresh_tokens
                SET used = TRUE
                WHERE token_hash = ?
                """,
                hash
        );

        return Optional.of(
                issueTokens(user.get(), session.sessionId())
        );
    }

    // Выход из текущей сессии
    @Transactional
    public void logout(String refreshToken) {

        String hash = hashToken(refreshToken);

        jdbcTemplate.update("""
                UPDATE refresh_sessions
                SET revoked = TRUE
                WHERE session_id IN (
                    SELECT session_id
                    FROM refresh_tokens
                    WHERE token_hash = ?
                )
                """,
                hash
        );
    }

    private void revokeSession(String sessionId) {

        jdbcTemplate.update("""
                UPDATE refresh_sessions
                SET revoked = TRUE
                WHERE session_id = ?
                """,
                sessionId
        );
    }

    private LoginResponse issueTokens(
            UserEntity user,
            String sessionId
    ) {

        String accessToken =
                jwtService.generateToken(user.getIdUser());

        String refreshToken = generateRefreshToken();

        jdbcTemplate.update("""
                INSERT INTO refresh_tokens
                    (token_hash, session_id, used)
                VALUES (?, ?, FALSE)
                """,
                hashToken(refreshToken),
                sessionId
        );

        return new LoginResponse(
                user.getIdUser(),
                user.getLogin(),
                accessToken,
                refreshToken
        );
    }

    // Генерация случайного Refresh Token
    private String generateRefreshToken() {

        byte[] bytes = new byte[TOKEN_BYTES];

        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // Хеширование токена перед сохранением в БД
    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 недоступен", e
            );
        }
    }
}