package com.gdgoc.project.repository;

import com.gdgoc.project.entity.Course;
import com.gdgoc.project.entity.CourseAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CourseAnalysisRepository extends JpaRepository<CourseAnalysis, Long> {
//    // 과목 단위 분석 결과 조회
//    Optional<CourseAnalysis> findByCourse_CourseIdAndAnalysisScopeAndSectionIsNull(Long courseId, String analysisScope);
//
//    // 분반 단위 분석 결과 조회
//    Optional<CourseAnalysis> findByCourse_CourseIdAndSection_SectionIdAndAnalysisScope(
//            Long courseId,
//            Long sectionId,
//            String analysisScope
//    );

    // 과목 및 교수자 단위 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndProfessor_ProfessorIdAndAnalysisScopeAndSectionIsNull(
            Long courseId,
            Long professorId,
            String analysisScope
    );

    // 교수자 정보가 없는 과목 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndProfessorIsNullAndAnalysisScopeAndSectionIsNull(
            Long courseId,
            String analysisScope
    );

    // 분반 및 교수자 단위 분석 결과 조회
    Optional<CourseAnalysis> findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope(
            Long courseId,
            Long sectionId,
            Long professorId,
            String analysisScope
    );

    // 교수자 정보가 없는 분반 단위 분석 결과 조회
    Optional<CourseAnalysis>
    findByCourse_CourseIdAndSection_SectionIdAndProfessorIsNullAndAnalysisScope(
            Long courseId,
            Long sectionId,
            String analysisScope
    );

    Long course(Course course);
}
