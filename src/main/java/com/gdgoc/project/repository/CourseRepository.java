package com.gdgoc.project.repository;

import com.gdgoc.project.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Query("""
            SELECT c FROM Course c
            WHERE (:keyword IS NULL
                OR c.courseName LIKE CONCAT('%', :keyword, '%'))
            AND (:category IS NULL
                OR c.category = :category)
            """)
    Page<Course> searchCourses(
            @Param("keyword") String keyword,
            @Param("category") String category,
            Pageable pageable
    );
}
