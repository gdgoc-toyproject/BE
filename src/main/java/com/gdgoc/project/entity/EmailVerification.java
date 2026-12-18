package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Entity
@Table(name = "email_verifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailVerification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "verification_id")
    private Long verificationId;

    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EmailVerificationPurpose purpose;

    @Column(name = "code_hash", nullable = false, length = 255)
    private String codeHash;

    @Column(name = "token_hash", length = 64)
    private String tokenHash;

    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 신규 이메일 인증 생성
    public static EmailVerification create(
            String email,
            EmailVerificationPurpose purpose,
            String codeHash,
            LocalDateTime now
    ) {
        EmailVerification verification = new EmailVerification();

        verification.email = email;
        verification.purpose = purpose;
        verification.createdAt = now;

        verification.issueCode(codeHash, now);

        return verification;
    }

    // 인증번호 발급 및 재발급
    public void issueCode(String codeHash, LocalDateTime now) {
        this.codeHash = codeHash;
        this.expiresAt = now.plusMinutes(5);
        this.failedAttempts = 0;

        // 이전 인증 상태 및 토큰 초기화
        this.tokenHash = null;
        this.verifiedAt = null;
        this.tokenExpiresAt = null;
        this.consumedAt = null;

        this.updatedAt = now;
    }

    // 인증번호 만료 여부
    public boolean isCodeExpired(LocalDateTime now) {
        return !now.isBefore(expiresAt);
    }

    // 재발송 가능 여부
    public boolean canResend(LocalDateTime now) {
        return !now.isBefore(expiresAt.minusMinutes(4));
    }

    // 인증 실패 횟수 증가
    public void increaseFailedAttempts() {
        this.failedAttempts++;
    }

    // 인증 실패 횟수 초과 여부
    public boolean isAttemptsExceeded() {
        return failedAttempts >= 5;
    }

    // 이미 인증되었는지 확인
    public boolean isVerified() {
        return verifiedAt != null;
    }

    // 이메일 인증 성공 및 토큰 발급
    public void verify(String tokenHash, LocalDateTime now) {
        this.verifiedAt = now;
        this.tokenHash = tokenHash;
        this.tokenExpiresAt = now.plusMinutes(10);
    }

    // 인증 토큰 만료 여부
    public boolean isTokenExpired(LocalDateTime now) {
        return tokenExpiresAt == null || !now.isBefore(tokenExpiresAt);
    }

    // 인증 토큰 사용 여부
    public boolean isConsumed() {
        return consumedAt != null;
    }

    // 인증 토큰 사용 완료 처리
    public void consume(LocalDateTime now) {
        this.consumedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }

}
