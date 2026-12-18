package com.gdgoc.project.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailVerificationCleanupScheduler {

    private final JdbcTemplate jdbcTemplate;

    // 매시간 만료된 이메일 인증 데이터 정리
    @Scheduled(cron = "0 0 * * * *", zone = "UTC")
    public void cleanupExpiredData() {
        LocalDateTime cutoff = LocalDateTime.now(ZoneOffset.UTC).minusDays(1);

        // 인증번호 및 인증 토큰이 모두 만료된 데이터 삭제
        int deletedVerifications = jdbcTemplate.update("""
                DELETE FROM email_verifications
                WHERE expires_at < ?
                  AND (
                      token_expires_at IS NULL
                      OR token_expires_at < ?
                  )
                LIMIT 1000
                """, cutoff, cutoff);

        // 만료된 요청 횟수 제한 데이터 삭제
        int deletedRateLimits = jdbcTemplate.update("""
                DELETE FROM email_verification_rate_limits
                WHERE expires_at < ?
                LIMIT 1000
                """, cutoff);

        log.info(
                "만료된 이메일 인증 데이터 정리 완료: 인증 {}건, 요청 제한 {}건",
                deletedVerifications,
                deletedRateLimits
        );
    }
}
