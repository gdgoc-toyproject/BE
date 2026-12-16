package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "refresh_token_id")
    private Long refreshTokenId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private LoginSession loginSession;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    // refresh token 생성
    public static RefreshToken create(LoginSession loginSession, String tokenHash, LocalDateTime createdAt, LocalDateTime expiresAt) {
        RefreshToken refreshToken = new RefreshToken();

        refreshToken.loginSession = loginSession;
        refreshToken.tokenHash = tokenHash;
        refreshToken.createdAt = createdAt;
        refreshToken.expiresAt = expiresAt;
        refreshToken.usedAt = null;

        return refreshToken;
    }

    // 사용된 응답인지 확인
    public boolean isUsed() {
        return usedAt != null;
    }

    // 만료 여부 확인
    public boolean isExpired(LocalDateTime now) {
        return !expiresAt.isAfter(now);
    }

    // 토큰 사용 처리
    public void markAsUsed(LocalDateTime now) {
        this.usedAt = now;
    }
}
