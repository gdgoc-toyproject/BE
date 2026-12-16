package com.gdgoc.project.service;

import com.gdgoc.project.entity.LoginSession;
import com.gdgoc.project.entity.RefreshToken;
import com.gdgoc.project.global.jwt.JwtTokenProvider;
import com.gdgoc.project.repository.LoginSessionRepository;
import com.gdgoc.project.repository.RefreshTokenRepository;
import com.nimbusds.oauth2.sdk.token.AccessToken;
import jdk.jfr.TransitionTo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final LoginSessionRepository loginSessionRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final SecureRandom secureRandom = new SecureRandom();

    // 재발급 응답
    public record TokenPair(String accessToken, String refreshToken, LocalDateTime expiresAt) {
        @Override
        public String toString() {
            return "TokenPair[REDACTED]";
        }
    }

    // 최초 로그인 시 refresh token 발급
    // 새 로그인 세션을 생성한 트랜잭션에서 호출
    @Transactional(propagation = Propagation.MANDATORY)
    public String issueInitial(LoginSession session) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if(!session.isRememberMe() || !session.isActive(now)) {
            throw new IllegalStateException("Refresh Token을 발급할 수 없는 세션입니다.");
        }

        return createAndSaveToken(session, now);
    }

    // access token 및 refresh token 재발급
    @Transactional
    public Optional<TokenPair> refresh(String rawToken) {
        // 1. 입력값 검증
        if(rawToken == null || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return Optional.empty();
        }

        // 2. refresh token 해싱
        String tokenHash = hashToken(rawToken);

        // 3. 연결된 세션 ID 조회
        String sessionId = refreshTokenRepository.findSessionIdByTokenHash(tokenHash).orElse(null);

        if(sessionId == null) {
            return Optional.empty();
        }

        // 4. 로그인 세션 잠금 및 조회
        LoginSession session = loginSessionRepository.findBySessionIdForUpdate(sessionId).orElse(null);

        if(session == null) {
            return Optional.empty();
        }

        // 5. refresh token 잠금 및 조회
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHashForUpdate(tokenHash).orElse(null);

        if(refreshToken == null) {
            return Optional.empty();
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // 6. 세션 유효성 검증
        if(!session.isRememberMe() || !session.isActive(now)) {
            return Optional.empty();
        }

        // 7. 기존 토큰 재사용 감지
        if(refreshToken.isUsed()) {
            // 탈취 가능성이 있으므로 해당 세션 전체 폐기
            session.revoke(now);

            return Optional.empty();
        }

        // 8. refresh token 만료 확인
        if(refreshToken.isExpired(now)) {
            return Optional.empty();
        }

        // 9. 기존 refresh token 사용 처리
        refreshToken.markAsUsed(now);

        // 10. 새로운 refresh token 발급
        String newRefreshToken = createAndSaveToken(session, now);

        // 11. 새로운 access token 발급
        String newAccessToken = jwtTokenProvider.generateAccessToken(
                session.getUser().getUserId(),
                session.getSessionId()
        );

        // 12. 발급 결과 반환
        return Optional.of(new TokenPair(newAccessToken, newRefreshToken, session.getExpiresAt()));
    }

    // refresh token 생성 및 db 저장
    private String createAndSaveToken(LoginSession session, LocalDateTime now) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = RefreshToken.create(session, tokenHash, now, session.getExpiresAt());

        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    // SHA-256 해싱
    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 알고리즘을 사용할 수 없습니다.", e);
        }
    }

    // refresh token을 이용한 로그인 세션 폐기
    @Transactional
    public void revokeByRefreshToken(String rawToken) {

        // refresh token 형식 검증
        if(rawToken == null || !rawToken.matches("[A-Za-z0-9_-]{43}")) {
            return;
        }

        // refresh token 해싱
        String tokenHash = hashToken(rawToken);

        // 연결된 로그인 세션 ID 조회
        String sessionId = refreshTokenRepository
                .findSessionIdByTokenHash(tokenHash)
                .orElse(null);

        if(sessionId == null) {
            return;
        }

        // 로그인 세션 잠금 및 조회
        LoginSession session = loginSessionRepository
                .findBySessionIdForUpdate(sessionId)
                .orElse(null);

        if(session == null) {
            return;
        }

        // refresh token 잠금 및 조회
        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElse(null);

        if(refreshToken == null) {
            return;
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // 세션 및 토큰 유효성 확인
        if(!session.isRememberMe() || !session.isActive(now) || refreshToken.isExpired(now)) {
            return;
        }

        // 로그인 세션 폐기
        session.revoke(now);
    }
}
