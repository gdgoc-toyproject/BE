package com.gdgoc.project.service.auth;

import com.gdgoc.project.entity.LoginSession;
import com.gdgoc.project.repository.LoginSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.gdgoc.project.entity.User;
import org.springframework.beans.factory.annotation.Value;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class LoginSessionService {

    private final LoginSessionRepository loginSessionRepository;

    @Value("${jwt.access-expiration}")
    private long accessExpiration;

    // 로그인 세션 생성
    @Transactional
    public String createSession(User user) {
//        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
//
//        LoginSession session = LoginSession.create(user, false, now, now.plusNanos(accessExpiration * 1_000_000L));
//        LoginSession savedSession = loginSessionRepository.save(session);
//
//        return savedSession.getSessionId();
        return createSession(user, false).getSessionId();
    }

    // 로그인 유지 여부에 따른 세션 생성
    @Transactional
    public LoginSession createSession(User user, boolean rememberMe) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        LocalDateTime expiresAt = rememberMe
                ? now.plusDays(14)
                : now.plusNanos(accessExpiration * 1_000_000L);

        LoginSession session = LoginSession.create(user, rememberMe, now, expiresAt);
        return loginSessionRepository.save(session);
    }

    // 로그인 세션 유효성 검사
    @Transactional(readOnly = true)
    public boolean isActive(String sessionId, Long userId) {
        if(sessionId == null || sessionId.isBlank() || userId == null) {
            return false;
        }

        return loginSessionRepository.existsBySessionIdAndUser_UserIdAndRevokedAtIsNullAndExpiresAtAfter(sessionId, userId, LocalDateTime.now(ZoneOffset.UTC));
    }

    // 로그인 세션 폐기
    @Transactional
    public void revokeSession(String sessionId, Long userId) {
        loginSessionRepository.revokeSession(sessionId, userId, LocalDateTime.now(ZoneOffset.UTC));
    }

    // 사용자의 전체 로그인 세션 폐기
    @Transactional
    public void revokeAllSessions(Long userId) {
        loginSessionRepository.revokeAllSessionsByUserId(userId, LocalDateTime.now(ZoneOffset.UTC));
    }
}
