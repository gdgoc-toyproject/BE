package com.gdgoc.project.controller;

import com.gdgoc.project.dto.InterestRequest;
import com.gdgoc.project.dto.InterestResponse;
import com.gdgoc.project.dto.InterestUpdateResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.UserInterestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Tag(name = "USER", description = "사용자 관련 API")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/users/me/interests")
@RequiredArgsConstructor
public class UserInterestController {

    private final UserInterestService userInterestService;
    private final UserRepository userRepository;

    // 관심 분야 저장 및 수정
    @Operation(
            summary = "관심 분야 저장 및 수정",
            description = "기존 관심 분야를 요청받은 목록으로 대체합니다."
    )
    @PutMapping
    public ApiResponse<InterestUpdateResponse> updateInterests(
            @RequestBody InterestRequest request, Principal principal
            ) {
        Long userId = getCurrentUserId(principal);

        return ApiResponse.success(userInterestService.updateInterests(userId, request));
    }

    // 관심 분야 조회
    @Operation(
            summary = "관심 분야 조회",
            description = "로그인한 사용자의 관심 분야 목록을 조회합니다."
    )
    @GetMapping
    public ApiResponse<InterestResponse> getInterests(Principal principal) {
        Long userId = getCurrentUserId(principal);
        return ApiResponse.success(userInterestService.getInterests(userId));
    }

    private Long getCurrentUserId(Principal principal) {
        if(principal == null) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED))
                .getUserId();
    }
}
