package com.gdgoc.project.repository;

import com.gdgoc.project.entity.User;
import com.gdgoc.project.entity.UserFavoriteCourse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserFavoriteCourseRepository extends JpaRepository<UserFavoriteCourse, Long> {
    boolean existsByUser_UserIdAndCourseSection_SectionId(Long userId, Long sectionId);
    List<UserFavoriteCourse> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUser_UserIdAndCourseSection_SectionId(Long userId, Long sectionId);
}
