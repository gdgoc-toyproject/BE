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
import com.gdgoc.project.dto.AiRecommendationRequest;
import com.gdgoc.project.dto.AiRecommendationResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.gdgoc.project.dto.RecommendationRequest;
import java.util.Map;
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

    // AI 강의 추천 요청 API-->로그인 구현하고 쓰기
//    @Operation(summary = "AI 강의 추천 요청", description = "성향 테스트 및 중요도 응답을 기반으로 맞춤형 강의를 추천합니다.")
//    @SecurityRequirement(name = "bearerAuth")
//    @PostMapping("/recommendations")
//    public ApiResponse<AiRecommendationResponse> recommend(
//            @RequestBody AiRecommendationRequest request, Principal principal
//    ) {
//        Long userId = getCurrentUserId(principal);
//
//        AiRecommendationRequest aiRequest = new AiRecommendationRequest(userId, request.answers(), request.importanceWeights(), request.nlpResponse());
//
//        return ApiResponse.success(recommendationService.recommend(aiRequest));
//    }

    // AI 강의 추천 요청 API
    @Operation(
            summary = "AI 강의 추천 요청",
            description = "성향 테스트 및 중요도 응답을 기반으로 맞춤형 강의를 추천합니다."
    )
    @PostMapping("/recommendations")
    public ApiResponse<Map<String, Long>> recommend(
            @RequestBody RecommendationRequest request
    ) {
        Long recommendationId = recommendationService.recommend(request);
        return ApiResponse.success(Map.of("recommendationId", recommendationId));
    }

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
