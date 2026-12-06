package com.gdgoc.project.controller;

import com.gdgoc.project.dto.RecommendationHistoryResponse;
import com.gdgoc.project.dto.RecommendationResponse;
import com.gdgoc.project.entity.Recommendation;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.RecommendationItemRepository;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.RecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@Tag(name = "RECOMMENDATION", description = "맞춤형 강의 추천 관련 API")
@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserRepository userRepository;
    private final RecommendationItemRepository recommendationItemRepository;

    // 추천 결과 상세 조회 API
    @Operation(summary = "추천 결과 상세 조회", description = "추천 결과와 추천 과목 목록을 조회합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/recommendations/{recommendationId}")
    public ApiResponse<RecommendationResponse> getRecommendation(
            @Parameter(description = "추천 결과 ID", example = "1")
            @PathVariable("recommendationId")
            Long recommendationId,
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);

        return ApiResponse.success(
                recommendationService.getRecommendation(userId, recommendationId));
    }

    // 내 추천 기록 조회 API
    @Operation(summary = "내 추천 기록 조회", description = "현재 사용자의 전체 추천 기록을 최신순으로 조회합니다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/users/me/recommendations")
    public ApiResponse<List<RecommendationHistoryResponse>> getRecommendationHistory(Principal principal) {
        Long userId = getCurrentUserId(principal);

        return ApiResponse.success(recommendationService.getRecommendationHistory(userId));
    }

    // 현재 사용자 ID 조회
    private Long getCurrentUserId(Principal principal) {
        if(principal == null) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        User user = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                        new CustomException(ErrorCode.UNAUTHORIZED));

        return user.getUserId();
    }
}
