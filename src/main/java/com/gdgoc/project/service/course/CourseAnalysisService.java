
package com.gdgoc.project.service.course;

import com.gdgoc.project.client.CourseAnalysisClient;
import com.gdgoc.project.dto.CourseAnalysisResponse;
import com.gdgoc.project.dto.ai.AiAggregatedResult;
import com.gdgoc.project.dto.ai.AiAnalysisRequest;
import com.gdgoc.project.dto.ai.AiAnalysisResponse;
import com.gdgoc.project.dto.ai.AiReviewRequest;
import com.gdgoc.project.entity.*;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseRepository;
import com.gdgoc.project.repository.CourseReviewRepository;
import com.gdgoc.project.repository.CourseAnalysisRepository;
import com.gdgoc.project.repository.CourseSectionRepository;
import com.gdgoc.project.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseAnalysisService {

    private final CourseRepository courseRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CourseAnalysisClient courseAnalysisClient;
    private final CourseAnalysisRepository courseAnalysisRepository;
    private final CourseSectionRepository courseSectionRepository;
    private final ProfessorRepository professorRepository;

    // 강의평 AI 분석 요청
    @Transactional
    public AiAnalysisResponse analyzeCourse(Long courseId) {

        // 과목 존재 여부 확인
        if (!courseRepository.existsById(courseId)) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }

        // 과목별 강의평 조회
        List<CourseReview> reviews =
                courseReviewRepository.findAllForAnalysis(courseId);

        // 분석할 강의평이 없는 경우
        if (reviews.isEmpty()) {
            throw new CustomException(
                    ErrorCode.INSUFFICIENT_COURSE_DATA);
        }

        // AI 요청 데이터 구성
        List<AiReviewRequest> aiReviews = reviews.stream()
                .map(review -> new AiReviewRequest(
                        String.valueOf(review.getReviewId()),
                        review.getCourse().getCourseId(),
                        review.getSection() != null
                                ? review.getSection().getSectionId()
                                : null,
                        review.getProfessor() != null
                                ? review.getProfessor().getProfessorId()
                                : null,
                        review.getContent()
                ))
                .toList();

        AiAnalysisRequest request =
                new AiAnalysisRequest(aiReviews);

        // AI 서버 호출
        AiAnalysisResponse response =
                courseAnalysisClient.analyze(request);

        // AI 응답 유효성 검증
        if (response == null
                || response.getAggregatedResults() == null
                || response.getAggregatedResults().isEmpty()) {

            throw new CustomException(ErrorCode.AI_SERVER_ERROR);
        }

        // AI 분석 결과 DB 저장
        saveAnalysisResults(courseId, response);

        return response;
    }

    // AI 분석 결과 저장 및 갱신
    private void saveAnalysisResults(
            Long courseId,
            AiAnalysisResponse response
    ) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.COURSE_NOT_FOUND));

        for (AiAggregatedResult result
                : response.getAggregatedResults()) {

            Long sectionId = result.getSectionId();
            Long professorId = result.getProfessorId();
            String scope = result.getAnalysisScope();

            // AI 응답의 과목 ID 검증
            if (!courseId.equals(result.getCourseId())) {
                throw new CustomException(ErrorCode.AI_SERVER_ERROR);
            }

            CourseSection section = null;
            Professor professor = null;

            // 교수자 정보 조회
            if (professorId != null) {
                professor = professorRepository.findById(professorId)
                        .orElseThrow(() ->
                                new CustomException(
                                        ErrorCode.AI_SERVER_ERROR));
            }

            Optional<CourseAnalysis> existingAnalysis;

            // 분반 단위 분석
            if ("section".equals(scope) && sectionId != null) {

                section = courseSectionRepository.findById(sectionId)
                        .orElseThrow(() ->
                                new CustomException(
                                        ErrorCode.SECTION_NOT_FOUND));

                // 분반과 과목 ID 일치 여부 검증
                if (!courseId.equals(
                        section.getCourse().getCourseId())) {

                    throw new CustomException(
                            ErrorCode.AI_SERVER_ERROR);
                }

                // 교수자 ID가 있는 경우 분반의 교수자와 일치하는지 검증
                if (professorId != null
                        && (section.getProfessor() == null
                        || !professorId.equals(
                        section.getProfessor().getProfessorId()))) {

                    throw new CustomException(
                            ErrorCode.AI_SERVER_ERROR);
                }

                // 교수자별 분반 분석 결과 조회
                if (professorId != null) {

                    existingAnalysis = courseAnalysisRepository
                            .findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope(
                                    courseId,
                                    sectionId,
                                    professorId,
                                    scope
                            );

                } else {

                    existingAnalysis = courseAnalysisRepository
                            .findByCourse_CourseIdAndSection_SectionIdAndProfessorIsNullAndAnalysisScope(
                                    courseId,
                                    sectionId,
                                    scope
                            );
                }

                // 과목 단위 분석
            } else if ("course".equals(scope) && sectionId == null) {

                // 교수자별 과목 분석 결과 조회
                if (professorId != null) {

                    existingAnalysis = courseAnalysisRepository
                            .findByCourse_CourseIdAndProfessor_ProfessorIdAndAnalysisScopeAndSectionIsNull(
                                    courseId,
                                    professorId,
                                    scope
                            );

                } else {

                    existingAnalysis = courseAnalysisRepository
                            .findByCourse_CourseIdAndProfessorIsNullAndAnalysisScopeAndSectionIsNull(
                                    courseId,
                                    scope
                            );
                }

            } else {

                throw new CustomException(ErrorCode.AI_SERVER_ERROR);
            }

            // 기존 분석 결과가 있는 경우 갱신
            if (existingAnalysis.isPresent()) {

                CourseAnalysis analysis = existingAnalysis.get();

                analysis.update(
                        professor,
                        result.getReviewCount(),
                        result.getAnalyzedReviewCount(),
                        result.getInsufficientData(),
                        result.getScores(),
                        result.getAvoidanceCounts(),
                        result.getFeatures()
                );

            } else {

                // 신규 분석 결과 저장
                CourseAnalysis analysis = CourseAnalysis.create(
                        course,
                        section,
                        professor,
                        scope,
                        result.getReviewCount(),
                        result.getAnalyzedReviewCount(),
                        result.getInsufficientData(),
                        result.getScores(),
                        result.getAvoidanceCounts(),
                        result.getFeatures()
                );

                courseAnalysisRepository.save(analysis);
            }
        }
    }

    // 과목 및 분반별 분석 결과 조회
    @Transactional(readOnly = true)
    public CourseAnalysisResponse getAnalysis(
            Long courseId,
            Long sectionId,
            Long professorId
    ) {

        if (!courseRepository.existsById(courseId)) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }

        Optional<CourseAnalysis> existingAnalysis;

        // 과목 단위 분석 결과 조회
        if (sectionId == null) {

            if (professorId != null) {

                existingAnalysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndProfessor_ProfessorIdAndAnalysisScopeAndSectionIsNull(
                                courseId,
                                professorId,
                                "course"
                        );

            } else {

                existingAnalysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndProfessorIsNullAndAnalysisScopeAndSectionIsNull(
                                courseId,
                                "course"
                        );
            }

            // 분반 단위 분석 결과 조회
        } else {

            if (professorId != null) {

                existingAnalysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope(
                                courseId,
                                sectionId,
                                professorId,
                                "section"
                        );

            } else {

                existingAnalysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndSection_SectionIdAndProfessorIsNullAndAnalysisScope(
                                courseId,
                                sectionId,
                                "section"
                        );
            }
        }

        CourseAnalysis analysis = existingAnalysis
                .orElseThrow(() ->
                        new CustomException(ErrorCode.ANALYSIS_NOT_FOUND));

        return new CourseAnalysisResponse(
                analysis.getCourseAnalysisId(),
                analysis.getCourse().getCourseId(),
                analysis.getSection() != null
                        ? analysis.getSection().getSectionId()
                        : null,
                analysis.getProfessor() != null
                        ? analysis.getProfessor().getProfessorId()
                        : null,
                analysis.getAnalysisScope(),
                analysis.getReviewCount(),
                analysis.getAnalyzedReviewCount(),
                analysis.getInsufficientData(),
                analysis.getScores(),
                analysis.getAvoidanceCounts(),
                analysis.getFeatureStatics(),
                analysis.getAnalyzedAt()
        );
    }

    // 추천 AI에 전달할 NLP 분석 데이터 조회
    @Transactional(readOnly = true)
    public Map<String, Object> getRecommendationNlpData() {

        List<CourseAnalysis> analyses =
                courseAnalysisRepository.findAll();

        // 분석 결과가 없는 경우
        if (analyses.isEmpty()) {
            throw new CustomException(
                    ErrorCode.INSUFFICIENT_COURSE_DATA);
        }

        // Entity를 AI 집계 결과 DTO로 변환
        List<AiAggregatedResult> aggregatedResults =
                analyses.stream()
                        .map(analysis -> new AiAggregatedResult(
                                analysis.getAnalysisScope(),
                                analysis.getCourse().getCourseId(),
                                analysis.getSection() != null
                                        ? analysis.getSection().getSectionId()
                                        : null,
                                analysis.getProfessor() != null
                                        ? analysis.getProfessor().getProfessorId()
                                        : null,
                                analysis.getReviewCount(),
                                analysis.getAnalyzedReviewCount(),
                                analysis.getInsufficientData(),
                                analysis.getScores(),
                                normalizeAvoidanceCounts(
                                        analysis.getAvoidanceCounts()),
                                analysis.getFeatureStatics()
                        ))
                        .toList();

        // 추천 AI 요청 형식에 맞게 구성
        return Map.of(
                "message", "NLP analysis results from database",
                "analysis_results", List.of(),
                "aggregated_results", aggregatedResults,
                "correction_logs", List.of()
        );
    }

    // 기존 NLP 분석 데이터와의 호환성 처리
    private Map<String, Integer> normalizeAvoidanceCounts(
            Map<String, Integer> avoidanceCounts
    ) {

        if (avoidanceCounts != null) {
            return avoidanceCounts;
        }

        Map<String, Integer> counts = new HashMap<>();

        counts.put("PRESENTATION", null);
        counts.put("TEAM_PROJECT", null);
        counts.put("WEEKLY_ASSIGNMENT", null);
        counts.put("EXAM_HEAVY", null);
        counts.put("STRICT_ATTENDANCE", null);

        return counts;
    }
}
