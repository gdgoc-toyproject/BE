package com.gdgoc.project.repository;

import com.gdgoc.project.entity.EmailVerification;
import com.gdgoc.project.entity.EmailVerificationPurpose;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface EmailVerificationRepository extends JpaRepository<EmailVerification, Long> {

    // 이메일 및 인증 목적을 기준으로 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerification> findByEmailAndPurpose(String email, EmailVerificationPurpose purpose);

    // 인증 토큰 해시로 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerification> findByTokenHash(String tokenHash);

    @Modifying
    @Query(value = """
        INSERT INTO email_verifications (
            email, purpose, code_hash,
            failed_attempts, expires_at,
            created_at, updated_at
        )
        VALUES (
            :email, :purpose, :codeHash,
            0, :now, :now, :now
        )
        ON DUPLICATE KEY UPDATE
            verification_id = verification_id
        """, nativeQuery = true)
    void insertIfAbsent(
            @Param("email") String email,
            @Param("purpose") String purpose,
            @Param("codeHash") String codeHash,
            @Param("now") LocalDateTime now
    );

}
