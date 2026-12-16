
package com.gdgoc.project.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/webhooks/kakao")
public class KakaoUnlinkWebhookController {

    private final JdbcTemplate jdbcTemplate;

    @Value("${kakao.app-id:}")
    private String kakaoAppId;

    @Value("${kakao.webhook-admin-key:}")
    private String webhookAdminKey;

    private static final Set<String> ALLOWED_REFERRER_TYPES = Set.of(
            "ACCOUNT_DELETE",
            "FORCED_ACCOUNT_DELETE",
            "UNLINK_FROM_ADMIN",
            "UNLINK_FROM_APPS",
            "INCOMPLETE_SIGN_UP"
    );

    @PostMapping(
            value = "/unlink",
            consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE
    )
    public ResponseEntity<Void> unlink(
            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false
            ) String authorization,

            @RequestParam(
                    value = "app_id",
                    required = false
            ) String appId,

            @RequestParam(
                    value = "user_id",
                    required = false
            ) String providerId,

            @RequestParam(
                    value = "referrer_type",
                    required = false
            ) String referrerType
    ) {
        log.info("Kakao webhook controller reached");
        log.info("Webhook key configured: {}", !webhookAdminKey.isBlank());
        log.info("Authorization header present: {}", authorization != null);
        log.info("Authorization matched: {}", isValidAuthorization(authorization));

        if (!isValidAuthorization(authorization)) {
            return ResponseEntity.status(401).build();
        }

        if (kakaoAppId.isBlank()
                || !kakaoAppId.equals(appId)
                || providerId == null
                || !providerId.matches("[1-9][0-9]{0,18}")
                || referrerType == null
                || !ALLOWED_REFERRER_TYPES.contains(referrerType)) {

            return ResponseEntity.badRequest().build();
        }

        try {
            jdbcTemplate.update("""
                    INSERT INTO kakao_unlink_events (
                        social_account_id,
                        user_id,
                        received_at
                    )
                    SELECT
                        social_account_id,
                        user_id,
                        UTC_TIMESTAMP(6)
                    FROM social_accounts
                    WHERE provider = 'KAKAO'
                      AND provider_id = ?
                    ON DUPLICATE KEY UPDATE
                        received_at = kakao_unlink_events.received_at
                    """, providerId);

        } catch (DataAccessException e) {
            log.error("Failed to persist Kakao unlink event");
        }

        return ResponseEntity.ok().build();
    }

    private boolean isValidAuthorization(String authorization) {

        if (webhookAdminKey.isBlank() || authorization == null) {
            return false;
        }

        String expected = "KakaoAK " + webhookAdminKey;

        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                authorization.getBytes(StandardCharsets.UTF_8)
        );
    }
}
