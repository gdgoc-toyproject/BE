package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseAnalysisRepository extends JpaRepository<CourseAnalysis, Long> {
    // 과목 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndAnalysisScopeAndSectionIsNull(Long courseId, String analysisScope);

    // 분반 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndSection_SectionIdAndAnalysisScope(
            Long courseId,
            Long sectionId,
            String analysisScope
    );
}
