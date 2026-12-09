package com.gdgoc.project.controller;

import com.gdgoc.project.dto.UserProfileResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "PROFILE", description = "사용자 성향 프로필 관련 API")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/profiles")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService userProfileService;
    private final UserRepository userRepository;

    // 성향 분석 요청 API
    @Operation(summary = "사용자 성향 분석", description = "저장된 설문 응답을 기반으로 성향 점수를 계산하고 프로필을 저장합니다.")
    @PostMapping("/analyze/{answerId}")
    public ApiResponse<UserProfileResponse> analyzeProfile(
            @Parameter(description = "설문 응답 ID", example = "1")
            @PathVariable("answerId") Long answerId,
            @AuthenticationPrincipal Long userId
    ) {
        return ApiResponse.success(userProfileService.analyzeProfile(userId, answerId));
    }

    // 최신 성향 프로필 조회 API
    @Operation(summary = "최신 성향 프로필 조회", description = "로그인한 사용자의 가장 최근 성향 분석 결과를 조회합니다.")
    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getLatestProfile(@AuthenticationPrincipal Long userId) {

        return ApiResponse.success(userProfileService.getLatestProfile(userId));
    }
}


