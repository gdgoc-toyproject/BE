package com.gdgoc.project.repository;

import com.gdgoc.project.entity.RecommendationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RecommendationItemRepository extends JpaRepository<RecommendationItem, Long> {
    @Query("""
            SELECT i FROM RecommendationItem i
            JOIN FETCH i.course
            JOIN FETCH i.section s
            JOIN FETCH s.professor
            JOIN FETCH i.courseAnalysis
            WHERE i.recommendation.recommendationId = :recommendationId
            ORDER BY i.rankOrder ASC,
                     i.recommendationItemId ASC
            """)
    List<RecommendationItem> findItemsByRecommendationId(
            @Param("recommendationId") Long recommendationId
    );
}
