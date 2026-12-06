
package com.gdgoc.project.repository;

import com.gdgoc.project.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecommendationRepository
        extends JpaRepository<Recommendation, Long> {

    // 사용자별 추천 기록 조회
    @Query("""
            SELECT r FROM Recommendation r
            JOIN FETCH r.profile
            WHERE r.user.userId = :userId
            ORDER BY r.createdAt DESC,
                     r.recommendationId DESC
            """)
    List<Recommendation> findRecommendationByUserId(@Param("userId") Long userId);

}
