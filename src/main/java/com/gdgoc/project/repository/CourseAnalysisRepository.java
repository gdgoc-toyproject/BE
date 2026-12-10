package com.gdgoc.project.repository;

import com.gdgoc.project.entity.CourseAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseAnalysisRepository extends JpaRepository<CourseAnalysis, Long> {
    // 과목·교수자 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndProfessor_ProfessorIdAndAnalysisScopeAndSectionIsNull(
            Long courseId,
            Long professorId,
            String analysisScope
    );

    // 분반·교수자 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope(
            Long courseId,
            Long sectionId,
            Long professorId,
            String analysisScope
    );
}
