package com.gdgoc.project.service.recommendation;

import com.gdgoc.project.client.AiRecommendationClient;
import com.gdgoc.project.dto.RecommendationHistoryResponse;
import com.gdgoc.project.dto.RecommendationItemResponse;
import com.gdgoc.project.dto.RecommendationRequest;
import com.gdgoc.project.dto.RecommendationResponse;
import com.gdgoc.project.dto.ai.AiRecommendationRequest;
import com.gdgoc.project.dto.ai.AiRecommendationResponse;
import com.gdgoc.project.entity.Recommendation;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.RecommendationItemRepository;
import com.gdgoc.project.repository.RecommendationRepository;
import com.gdgoc.project.service.course.CourseAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationItemRepository recommendationItemRepository;
    private final AiRecommendationClient aiRecommendationClient;
    private final CourseAnalysisService courseAnalysisService;
    private final RecommendationSurveyService recommendationSurveyService;
    private final RecommendationSaveService recommendationSaveService;

    // AI 강의 추천 요청 및 결과 저장
    public Long recommend(Long userId, RecommendationRequest request) {

        // 요청 데이터 유효성 검사
        if(userId == null) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        if(request == null) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER);
        }

        Long profileId = request.profileId();

        if (profileId == null || profileId <=0) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER);
        }

        // DB에 저장된 NLP 분석 결과 조회
        Map<String, Object> nlpResponse = courseAnalysisService.getRecommendationNlpData();

        // 저장된 설문 응답을 AI 요청 형식으로 변환
        AiRecommendationRequest aiRequest =
                recommendationSurveyService.createAiRequest(
                        userId,
                        profileId,
                        nlpResponse
                );

        // 추천 AI 호출
        AiRecommendationResponse aiResponse = aiRecommendationClient.recommend(aiRequest);

        // AI 추천 결과 DB 저장
        Long recommendationId =
                recommendationSaveService.saveRecommendation(
                        userId,
                        profileId,
                        aiResponse
                );

        // 저장된 추천 기록 ID 반환
        return recommendationId;
    }

    // 추천 결과 상세 조회 API
    @Transactional(readOnly = true)
    public RecommendationResponse getRecommendation(Long userId, Long recommendationId)
    {
        // 추천 결과 존재 여부 확인
        Recommendation recommendation = recommendationRepository.findById(recommendationId)
                .orElseThrow(() -> new CustomException(ErrorCode.RECOMMENDATION_NOT_FOUND));

        if(!recommendation.getUser().getUserId().equals(userId)) {
            throw new CustomException(ErrorCode.RECOMMENDATION_ACCESS_DENIED);
        }

        List<RecommendationItemResponse> items =
                recommendationItemRepository
                        .findItemsByRecommendationId(recommendationId)
                        .stream()
                        .map(item -> new RecommendationItemResponse(
                                item.getRecommendationItemId(),
                                item.getCourse().getCourseId(),
                                item.getCourse().getCourseName(),
                                item.getSection() != null
                                        ? item.getSection().getSectionId()
                                        : null,

                                item.getSection() != null
                                        ? item.getSection().getSectionNumber()
                                        : null,

                                item.getProfessor() != null
                                        ? item.getProfessor().getProfessorId()
                                        : null,

                                item.getProfessor() != null
                                        ? item.getProfessor().getName()
                                        : null,
                                item.getCourseAnalysis().getCourseAnalysisId(),
                                item.getMatchScore(),
                                item.getRankOrder(),
                                item.getReason(),
                                item.getCautions()
                        ))
                        .toList();

        // 전체 추천 결과 반환
        return new RecommendationResponse(
                recommendation.getRecommendationId(),
                recommendation.getProfile().getProfileId(),
                recommendation.getStatus(),
                items,
                recommendation.getCreatedAt(),
                recommendation.getCompletedAt()
        );
    }

    // 내 추천 기록 조회
    @Transactional(readOnly = true)
    public List<RecommendationHistoryResponse> getRecommendationHistory(Long userId) {
        return recommendationRepository
                .findRecommendationByUserId(userId)
                .stream()
                .map(recommendation ->
                        new RecommendationHistoryResponse(
                                recommendation.getRecommendationId(),
                                recommendation.getProfile().getProfileId(),
                                recommendation.getStatus(),
                                recommendation.getCreatedAt(),
                                recommendation.getCompletedAt()
                        ))
                .toList();
    }
}
