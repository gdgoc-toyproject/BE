package com.gdgoc.project.controller;

import com.gdgoc.project.dto.UserProfileResponse;
import com.gdgoc.project.entity.UserProfile;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserProfileRepository;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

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
            Principal principal
    ) {
        Long userId = getCurrentUserId(principal);

        return ApiResponse.success(userProfileService.analyzeProfile(userId, answerId));
    }

    // 최신 성향 프로필 조회 API
    @Operation(summary = "최신 성향 프로필 조회", description = "로그인한 사용자의 가장 최근 성향 분석 결과를 조회합니다.")
    @GetMapping("/me")
    public ApiResponse<UserProfileResponse> getLatestProfile(Principal principal) {
        Long userId = getCurrentUserId(principal);

        return ApiResponse.success(userProfileService.getLatestProfile(userId));
    }

    // 로그인한 사용자 ID 조회
    private Long getCurrentUserId(Principal principal) {

        if (principal == null) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() ->
                        new CustomException(ErrorCode.UNAUTHORIZED)
                )
                .getUserId();
    }
}


