package com.gdgoc.project.service;

import com.gdgoc.project.dto.RecommendationItemResponse;
import com.gdgoc.project.dto.RecommendationResponse;
import com.gdgoc.project.entity.Course;
import java.util.Map;
import com.gdgoc.project.entity.Recommendation;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.RecommendationItemRepository;
import com.gdgoc.project.repository.RecommendationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.gdgoc.project.dto.RecommendationHistoryResponse;
import java.util.List;
import com.gdgoc.project.client.AiRecommendationClient;
import com.gdgoc.project.dto.AiRecommendationRequest;
import com.gdgoc.project.dto.AiRecommendationResponse;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationItemRepository recommendationItemRepository;
    private final AiRecommendationClient aiRecommendationClient;
    private final CourseAnalysisService courseAnalysisService;

    // AI 강의 추천 요청
    public AiRecommendationResponse recommend(AiRecommendationRequest request) {
        // DB에 저장된 NLP 분석 결과 조회
        Map<String, Object> nlpResponse = courseAnalysisService.getRecommendationNlpData();

        // 추천 AI 요청 데이터 구성
        AiRecommendationRequest aiRequest = new AiRecommendationRequest(request.userId(), request.answers(), request.importanceWeights(), nlpResponse);

        // 추천 AI 호출 및 결과 반환
        return aiRecommendationClient.recommend(aiRequest);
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

                                item.getSection() != null
                                        && item.getSection().getProfessor() != null
                                        ? item.getSection().getProfessor().getName()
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
