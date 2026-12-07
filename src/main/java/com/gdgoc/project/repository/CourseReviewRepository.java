package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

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

    // 과목별 강의 리뷰 목록 조회
    @Query(
            value = """
                SELECT r FROM CourseReview r
                JOIN FETCH r.course
                LEFT JOIN FETCH r.professor
                LEFT JOIN FETCH r.section s
                WHERE r.course.courseId = :courseId
                AND (:sectionId IS NULL
                    OR s.sectionId = :sectionId)
                """,
            countQuery = """
                SELECT COUNT(r)
                FROM CourseReview r
                LEFT JOIN r.section s
                WHERE r.course.courseId = :courseId
                AND (:sectionId IS NULL
                    OR s.sectionId = :sectionId)
                """
    )
    Page<CourseReview> findCourseReviews(
            @Param("courseId") Long courseId,
            @Param("sectionId") Long sectionId,
            Pageable pageable
    );

    // AI 분석용 강의평 조회
    @Query("""
        SELECT r FROM CourseReview r
        JOIN FETCH r.course
        LEFT JOIN FETCH r.professor
        LEFT JOIN FETCH r.section
        WHERE r.course.courseId = :courseId
        ORDER BY r.reviewId ASC
        """)
    List<CourseReview> findAllForAnalysis(
            @Param("courseId") Long courseId
    );


}
