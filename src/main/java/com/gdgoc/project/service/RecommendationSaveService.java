package com.gdgoc.project.service;

import com.gdgoc.project.dto.ai.AiRecommendationResponse;
import com.gdgoc.project.entity.*;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RecommendationSaveService {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationItemRepository recommendationItemRepository;
    private final UserProfileRepository userProfileRepository;
    private final CourseRepository courseRepository;
    private final CourseSectionRepository courseSectionRepository;
    private final CourseAnalysisRepository courseAnalysisRepository;

    @Transactional
    public Long saveRecommendation(Long userId, Long profileId, AiRecommendationResponse response) {
        // 성향 프로필 조회
        UserProfile profile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_PARAMETER));

        // 사용자와 프로필의 소유 관계 확인
        if (!profile.getUser().getUserId().equals(userId)) {
            throw new CustomException(ErrorCode.RECOMMENDATION_ACCESS_DENIED);
        }

        // AI 응답 유효성 검사
        if(response == null || response.recommendations() == null) {
            throw new CustomException(ErrorCode.AI_SERVER_ERROR);
        }

        // 추천 기록 생성 및 저장
        Recommendation recommendation = Recommendation.create(profile.getUser(), profile);
        recommendationRepository.save(recommendation);

        // 추천 과목별 결과 저장
        for (AiRecommendationResponse.Recommendation result : response.recommendations()) {
            Course course = courseRepository.findById(result.courseId())
                    .orElseThrow(() -> new CustomException(ErrorCode.COURSE_NOT_FOUND));

            CourseSection section = null;
            CourseAnalysis analysis;

            // 분반 단위 추천
            if (result.sectionId() != null) {
                section = courseSectionRepository.findById(result.sectionId())
                        .orElseThrow(() -> new CustomException(ErrorCode.SECTION_NOT_FOUND));

                // 분반이 해당 과목에 속하는지 확인
                if (!section.getCourse().getCourseId().equals(result.courseId())) {
                    throw new CustomException(ErrorCode.AI_SERVER_ERROR);
                }

                analysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope
                        (
                                result.courseId(), result.sectionId(), section.getProfessor().getProfessorId(), "section"
                        )
                        .orElseThrow(() -> new CustomException(ErrorCode.ANALYSIS_NOT_FOUND));
            } else {
                // 과목 단위 추천
                analysis = courseAnalysisRepository
                        .findByCourse_CourseIdAndProfessor_ProfessorIdAndAnalysisScopeAndSectionIsNull(
                                result.courseId(), result.professorId(), "course"
                        )
                        .orElseThrow(() -> new CustomException(ErrorCode.ANALYSIS_NOT_FOUND));
            }

            RecommendationItem item = RecommendationItem.create(
                    recommendation, course, section, analysis, result.matchScore(), result.rank(), result.reason(), result.cautions()
            );
            recommendationItemRepository.save(item);
        }
        return recommendation.getRecommendationId();
    }
}
