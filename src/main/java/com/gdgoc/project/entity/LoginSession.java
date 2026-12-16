package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "login_sessions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoginSession {

    @Id
    @Column(name = "session_id", length = 36)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "remember_me", nullable = false)
    private boolean rememberMe;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    public static LoginSession create(User user, boolean rememberMe, LocalDateTime createdAt, LocalDateTime expiresAt)
    {
        LoginSession session = new LoginSession();

        session.sessionId = UUID.randomUUID().toString();
        session.user = user;
        session.rememberMe = rememberMe;
        session.createdAt = createdAt;
        session.expiresAt = expiresAt;
        session.revokedAt = null;

        return session;
    }

    // 로그인 세션 유효성 확인
    public boolean isActive(LocalDateTime now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    // 로그인 세션 폐기
    public void revoke(LocalDateTime now) {
        if(revokedAt == null) {
            this.revokedAt = now;
        }
    }
}
