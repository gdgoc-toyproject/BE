package com.gdgoc.project.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class UserWithdrawalRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional(propagation = Propagation.MANDATORY)
    public boolean deleteAccount(Long userId) {

        // 1. 사용자 잠금 및 존재 여부 확인
        if(!lockUser(userId)) {
            return false;
        }

        // 2. 로그인 세션 잠금
        entityManager.createNativeQuery("""
                SELECT session_id
                FROM login_sessions
                WHERE user_id = :userId
                ORDER BY session_id
                FOR UPDATE
                """)
                .setParameter("userId", userId)
                .getResultList();

        // 3. 추천 결과 항목 삭제
        executeDelete("""
                DELETE FROM recommendation_items
                WHERE recommendation_id IN (
                SELECT recommendation_id
                FROM recommendations
                WHERE user_id = :userId
                )
                """, userId);

        // 4. 추천 기록 삭제
        executeDelete("""
                DELETE FROM recommendations
                WHERE user_id = :userId
                """, userId);

        // 5. 사용자 프로필 삭제
        executeDelete("""
                DELETE FROM user_profiles
                WHERE user_id = :userId
                """, userId);

        // 6. 설문 응답 삭제
        executeDelete("""
                DELETE FROM survey_answers
                WHERE user_id = :userId
                """, userId);

        // 7. 관심 분야 삭제
        executeDelete("""
                DELETE FROM user_interests
                WHERE user_id = :userId
                """, userId);

        // 8. 관심 과목 삭제
        executeDelete("""
                DELETE FROM user_favorite_courses
                WHERE user_id = :userId
                """, userId);

        // 9. Refresh Token 삭제
        executeDelete("""
                DELETE FROM refresh_tokens
                WHERE session_id IN (
                    SELECT session_id
                    FROM login_sessions
                    WHERE user_id = :userId
                )
                """, userId);

        // 10. 로그인 세션 삭제
        executeDelete("""
                DELETE FROM login_sessions
                WHERE user_id = :userId
                """, userId);

        // 11. 소셜 계정 연결 정보 삭제
        executeDelete("""
                DELETE FROM social_accounts
                WHERE user_id = :userId
                """, userId);

        // 12. 회원 정보 삭제
        int deleteUsers = executeDelete("""
                DELETE FROM users
                WHERE user_id = :userId
                """, userId);

        if(deleteUsers != 1) {
            throw new IllegalStateException("회원 정보 삭제에 실패했습니다.");
        }

        return true;
    }

    // 공통 sql 삭제 메서드
    private int executeDelete(String sql, Long userId) {
        return entityManager.createNativeQuery(sql)
                .setParameter("userId", userId)
                .executeUpdate();
    }

    // 사용자 잠금 및 존재 여부 확인
    @Transactional(propagation = Propagation.MANDATORY)
    public boolean lockUser(Long userId) {
        return !entityManager.createNativeQuery("""
            SELECT user_id
            FROM users
            WHERE user_id = :userId
            FOR UPDATE
            """)
                .setParameter("userId", userId)
                .getResultList()
                .isEmpty();
    }
}
