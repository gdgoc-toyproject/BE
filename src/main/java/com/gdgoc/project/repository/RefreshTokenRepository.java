package com.gdgoc.project.repository;

import com.gdgoc.project.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // 토큰과 연결된 세션 ID 조회
    @Query("""
            SELECT t.loginSession.sessionId
            FROM RefreshToken t
            WHERE t.tokenHash = :tokenHash
            """)
    Optional<String> findSessionIdByTokenHash(
            @Param("tokenHash") String tokenHash
    );

    // 재발급 대상 토큰 잠금 및 조회
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT t
            FROM RefreshToken t
            WHERE t.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );
}
