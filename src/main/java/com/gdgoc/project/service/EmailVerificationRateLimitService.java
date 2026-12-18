package com.gdgoc.project.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cglib.core.Local;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class EmailVerificationRateLimitService {

    private final JdbcTemplate jdbcTemplate;
    private final EmailVerificationCrypto crypto;

    // 인증번호 발송 요청 제한
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean allowSend(String email, String ip) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime hourStart = now.truncatedTo(ChronoUnit.HOURS);
        LocalDateTime dayStart = now.toLocalDate().atStartOfDay();

        return consume("SEND_IP_HOUR", ip, hourStart, hourStart.plusHours(1), 30)
                && consume("SEND_IP_DAY", ip, dayStart, dayStart.plusDays(1), 100)
                && consume(
                "SEND_EMAIL_HOUR", email,
                hourStart, hourStart.plusHours(1), 5
        ) && consume(
                "SEND_EMAIL_DAY", email,
                dayStart, dayStart.plusDays(1), 10
        );
    }

    // 인증번호 검증 요청 제한
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean allowVerify(String email, String ip) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        LocalDateTime hourStart = now.truncatedTo(ChronoUnit.HOURS);

        return consume("VERIFY_IP_HOUR", ip, hourStart, hourStart.plusHours(1), 60)
                && consume("VERIFY_EMAIL_HOUR", email,
                hourStart, hourStart.plusHours(1), 20);
    }

    // 요청 횟수 증가 및 제한 확인
    private boolean consume(
            String scope,
            String value,
            LocalDateTime windowStart,
            LocalDateTime expiresAt,
            int limit
    ) {
        String bucketKey = crypto.hashRateLimitKey(scope, value);

        jdbcTemplate.update("""
                INSERT INTO email_verification_rate_limits
                    (bucket_key, window_start,
                     request_count, expires_at)
                VALUES (?, ?, 1, ?)
                ON DUPLICATE KEY UPDATE
                    request_count = LEAST(request_count + 1, ?)
                """,
                bucketKey,
                windowStart,
                expiresAt,
                limit + 1
        );

        Integer count = jdbcTemplate.queryForObject("""
                SELECT request_count
                FROM email_verification_rate_limits
                WHERE bucket_key = ?
                  AND window_start = ?
                FOR UPDATE
                """,
                Integer.class,
                bucketKey,
                windowStart
        );

        return count != null && count <= limit;
    }
}
