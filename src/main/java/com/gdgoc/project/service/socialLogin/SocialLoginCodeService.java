package com.gdgoc.project.service.socialLogin;

import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SocialLoginCodeService {

    private static final long EXPIRATION_SECONDS = 60;
    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, LoginCode> codes = new ConcurrentHashMap<>();

    private record LoginCode(Long userId, Instant expiresAt, String codeChallenge) {}

    // 일회용 인증 코드 발급
    public String issue(Long userId, String codeChallenge) {

        if(codeChallenge == null || !codeChallenge.matches("[A-Za-z0-9_-]{43}")) {
            throw new CustomException(ErrorCode.SOCIAL_LOGIN_FAILED);
        }
        removeExpiredCodes();
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String code = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        codes.put(code, new LoginCode(userId, Instant.now().plusSeconds(EXPIRATION_SECONDS), codeChallenge));
        return code;
    }

    // 인증 코드 검증 및 사용 처리
    public Long consume(String code, String codeVerifier) {
        if(code == null || !code.matches("[A-Za-z0-9_-]{43}") || codeVerifier == null || !codeVerifier.matches("[A-Za-z0-9._~-]{43,128}")) {
            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }

        LoginCode loginCode = codes.get(code);

        // 존재하지 않는 코드
        if(loginCode == null) {
            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }
        // 만료된 코드
        if(!loginCode.expiresAt().isAfter(Instant.now())) {
            codes.remove(code, loginCode);

            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }

        // codeVerifier를 challenge로 변환
        String calculatedChallenge = createChallenge(codeVerifier);

        // challenge 일치 여부 검증
        if(!MessageDigest.isEqual(calculatedChallenge.getBytes(StandardCharsets.US_ASCII), loginCode.codeChallenge().getBytes(StandardCharsets.US_ASCII))) {
            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }

        // 인증 코드 사용 처리
        if(!codes.remove(code, loginCode)) {
            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }
        return loginCode.userId();
    }

    // codeVerifier를 SHA-256으로 해싱
    private String createChallenge(String codeVerifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 알고리즘을 사용할 수 없습니다.", e);
        }
    }

    // 만료된 인증 코드 제거
    private void removeExpiredCodes() {
        Instant now = Instant.now();

        codes.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
    }
}
