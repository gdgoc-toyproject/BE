package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseAnalysisRepository extends JpaRepository<CourseAnalysis, Long> {
}
