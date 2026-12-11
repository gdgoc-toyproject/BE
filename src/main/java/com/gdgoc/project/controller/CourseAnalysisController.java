package com.gdgoc.project.controller;

import com.gdgoc.project.client.CourseAnalysisClient;
import com.gdgoc.project.dto.AiAnalysisResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.CourseAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.gdgoc.project.dto.CourseAnalysisResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Profile("local")
@Tag(name = "AI ANALYSIS", description = "강의평 AI 분석 연동 테스트")
@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class CourseAnalysisController {

    private final CourseAnalysisService courseAnalysisService;

    @Operation(summary = "강의평 AI 분석 요청", description = "과목별 강의평을 Python AI 서버에 전달합니다.")
    @PostMapping("/courses/{courseId}")
    public ApiResponse<AiAnalysisResponse> analyzeCourse(
            @Parameter(description = "분석할 과목 ID", example = "1")
            @PathVariable("courseId") Long courseId
    ) {
        return ApiResponse.success(courseAnalysisService.analyzeCourse(courseId));
    }

    // 강의평 AI 분석 결과 조회
    @Operation(summary = "AI 강의평 분석 결과 조회", description = "저장된 과목 또는 분반별 AI 강의평 분석 결과를 조회합니다. ")
    @GetMapping("/courses/{courseId}")
    public ApiResponse<CourseAnalysisResponse> getAnalysis(
            @PathVariable Long courseId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long professorId
    ) {
        return ApiResponse.success(
                courseAnalysisService.getAnalysis(courseId, sectionId, professorId));
    }
}
