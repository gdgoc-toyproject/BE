package com.gdgoc.project.controller;

import com.gdgoc.project.dto.UserInfoResponse;
import com.gdgoc.project.dto.user.UpdateProfileRequest;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/me")
@Tag(name = "User", description = "회원 기본 정보 API")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    // 회원 기본 정보 조회
    @GetMapping("/info")
    @Operation(summary = "회원 기본 정보 조회")
    public ApiResponse<UserInfoResponse> getMyInfo(@AuthenticationPrincipal Long userId) {
        return ApiResponse.success(userService.getMyInfo(userId));
    }

    // 회원 기본 정보 수정
    @PutMapping("/info")
    @Operation(summary = "회원 기본 정보 수정")
    public ApiResponse<UserInfoResponse> updateMyInfo(@AuthenticationPrincipal Long userId, @Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.success(userService.updateMyInfo(userId, request));
    }
}
