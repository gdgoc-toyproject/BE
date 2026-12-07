package com.gdgoc.project.controller;

import com.gdgoc.project.dto.UserProfileResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.UserProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@Profile("local")
@Tag(
        name = "PROFILE TEST",
        description = "사용자 성향 프로필 개발용 API"
)
@RestController
@RequestMapping("/api/v1/test/profiles")
@RequiredArgsConstructor
public class UserProfileTestController {

    private final UserProfileService userProfileService;

    // 성향 분석 테스트
    @Operation(summary = "사용자 성향 분석 테스트")
    @PostMapping("/analyze/{userId}/{answerId}")
    public ApiResponse<UserProfileResponse> analyzeProfile(
            @PathVariable("userId") Long userId,
            @PathVariable("answerId") Long answerId
    ) {
        return ApiResponse.success(
                userProfileService.analyzeProfile(userId, answerId)
        );
    }

    // 최신 프로필 조회 테스트
    @Operation(summary = "최신 성향 프로필 조회 테스트")
    @GetMapping("/{userId}")
    public ApiResponse<UserProfileResponse> getLatestProfile(
            @PathVariable("userId") Long userId
    ) {
        return ApiResponse.success(
                userProfileService.getLatestProfile(userId)
        );
    }
}