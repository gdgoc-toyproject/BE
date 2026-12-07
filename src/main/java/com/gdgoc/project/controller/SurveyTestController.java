package com.gdgoc.project.controller;

import com.gdgoc.project.dto.SurveyAnswerRequest;
import com.gdgoc.project.dto.SurveyAnswerResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.SurveyAnswerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Profile("local")
@Tag(name = "SURVEY TEST", description = "성향 테스트 개발용 API")
@RestController
@RequestMapping("/api/v1/test/surveys")
@RequiredArgsConstructor
public class SurveyTestController {

    private final SurveyAnswerService surveyAnswerService;

    @Operation(
            summary = "성향 테스트 응답 저장 테스트",
            description = "로그인 없이 테스트용 사용자 ID를 통해 "
                    + "성향 테스트 응답 저장 기능을 검증합니다."
    )
    @PostMapping("/answers/{userId}")
    public ResponseEntity<ApiResponse<SurveyAnswerResponse>> saveAnswers(
            @PathVariable("userId") Long userId,
            @RequestBody SurveyAnswerRequest request
    ) {
        SurveyAnswerResponse response =
                surveyAnswerService.saveAnswers(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(response));
    }
}