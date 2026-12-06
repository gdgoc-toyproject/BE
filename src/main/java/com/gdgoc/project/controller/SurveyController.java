package com.gdgoc.project.controller;

import com.gdgoc.project.dto.SurveyAnswerRequest;
import com.gdgoc.project.dto.SurveyAnswerResponse;
import com.gdgoc.project.entity.SurveyAnswer;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.SurveyAnswerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@Tag(name = "SURVEY", description = "성향 테스트 관련 API")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/surveys")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyAnswerService surveyAnswerService;
    private final UserRepository userRepository;

    // 성향 테스트 응답 저장
    @Operation(summary = "성향 테스트 응답 저장", description = "사용자의 성향 테스트 응답을 JSON 형태로 저장합니다.")
    @PostMapping("/answers")
    public ResponseEntity<ApiResponse<SurveyAnswerResponse>> savedAnswers(
            @RequestBody SurveyAnswerRequest request, Principal principal
            ) {
        Long userId = getCurrentUserId(principal);
        SurveyAnswerResponse response = surveyAnswerService.saveAnswers(userId, request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }

    // 로그인한 사용자 id 조회
    private Long getCurrentUserId(Principal principal) {
        if(principal == null) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED))
                .getUserId();

    }
}
