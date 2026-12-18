
package com.gdgoc.project.service;

import com.gdgoc.project.entity.EmailVerificationPurpose;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

@Component
public class EmailVerificationCrypto {

    private final SecureRandom secureRandom = new SecureRandom();
    private final byte[] secretKey;

    public EmailVerificationCrypto(
            @Value("${auth.email-verification-secret}") String secret
    ) {
        this.secretKey = Base64.getDecoder().decode(secret);

        if (secretKey.length < 32) {
            throw new IllegalArgumentException(
                    "이메일 인증 비밀키는 32바이트 이상이어야 합니다."
            );
        }
    }

    // 6자리 인증번호 생성
    public String generateCode() {
        return String.format(
                Locale.ROOT,
                "%06d",
                secureRandom.nextInt(1_000_000)
        );
    }

    // 일회용 인증 토큰 생성
    public String generateToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    // 이메일 및 인증 목적에 결합한 인증번호 해시
    public String hashCode(String email,
                           EmailVerificationPurpose purpose,
                           String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));

            String value = email + "\n" + purpose.name() + "\n" + code;

            return HexFormat.of().formatHex(
                    mac.doFinal(value.getBytes(StandardCharsets.UTF_8))
            );

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("인증번호 해시 생성 실패", e);
        }
    }

    // 인증번호 해시 일치 여부 검증
    public boolean matchesCode(String email,
                               EmailVerificationPurpose purpose,
                               String code,
                               String storedHash) {
        String calculatedHash = hashCode(email, purpose, code);

        return MessageDigest.isEqual(
                calculatedHash.getBytes(StandardCharsets.US_ASCII),
                storedHash.getBytes(StandardCharsets.US_ASCII)
        );
    }

    // 인증 토큰 SHA-256 해싱
    public String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            return HexFormat.of().formatHex(
                    digest.digest(token.getBytes(StandardCharsets.UTF_8))
            );

        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("인증 토큰 해시 생성 실패", e);
        }
    }

    // 요청 횟수 제한용 식별자 HMAC 생성
    public String hashRateLimitKey(String score, String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secretKey, "HmacSHA256"));
            String data = "rate-limit\n" + score + "\n" + value;

            return HexFormat.of().formatHex(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("요청 제한 식별자 해시 생성 실패", e);
        }
    }
}
