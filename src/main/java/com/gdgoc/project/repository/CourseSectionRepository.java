package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseSectionRepository extends JpaRepository<CourseSection, Long> {
    @Query("""
            SELECT s FROM CourseSection s
            JOIN FETCH s.professor
            JOIN FETCH s.course
            WHERE s.course.courseId = :courseId
            AND (:year IS NULL OR s.year = :year)
            AND (:semester IS NULL OR s.semester = :semester)
            ORDER BY s.year DESC,
                     s.semester DESC,
                     s.sectionNumber ASC,
                     s.sectionId ASC
            """)
    List<CourseSection> findSectionByCourseId(
            @Param("courseId") Long courseId,
            @Param("year") Integer year,
            @Param("semester") Integer semester
    );

}
