package com.gdgoc.project.repository;

import com.gdgoc.project.entity.LoginSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.time.LocalDateTime;

public interface LoginSessionRepository extends JpaRepository<LoginSession, String> {

    boolean existsBySessionIdAndUser_UserIdAndRevokedAtIsNullAndExpiresAtAfter(String sessionId, Long userId, LocalDateTime now);

    @Modifying
    @Query("""
            UPDATE LoginSession s
            SET s.revokedAt = :now
            WHERE s.sessionId = :sessionId
            AND s.user.userId = :userId
            AND s.revokedAt IS NULL
            """)
    int revokeSession(
            @Param("sessionId") String sessionId,
            @Param("userId") Long userId,
            @Param("now") LocalDateTime now
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM LoginSession s
        WHERE s.sessionId = :sessionId
        """)
    Optional<LoginSession> findBySessionIdForUpdate(
            @Param("sessionId") String sessionId
    );
}
