package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    // 과목별 평균 평점 조회
    @Query("""
            SELECT AVG(r.rating)
            FROM CourseReview r
            WHERE r.course.courseId = :courseId
            """)
    Double findAverageRatingByCourseId(
            @Param("courseId") Long courseId
    );

    // 과목별 라뷰 개수 조회
    long countByCourse_CourseId(Long courseId);
}
