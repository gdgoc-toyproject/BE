package com.gdgoc.project.service;

import com.gdgoc.project.dto.RecommendationItemResponse;
import com.gdgoc.project.dto.RecommendationResponse;
import com.gdgoc.project.entity.Recommendation;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.RecommendationItemRepository;
import com.gdgoc.project.repository.RecommendationRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final RecommendationItemRepository recommendationItemRepository;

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
                                item.getSection().getSectionId(),
                                item.getSection().getSectionNumber(),
                                item.getSection().getProfessor().getName(),
                                item.getCourseAnalysis().getCourseAnalysisId(),
                                item.getMatchScore(),
                                item.getRankOrder(),
                                item.getReason(),
                                item.getCaution()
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
}
