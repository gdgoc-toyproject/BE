package com.gdgoc.project.controller;

import com.gdgoc.project.dto.CourseReviewListResponse;
import com.gdgoc.project.dto.CourseReviewResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.CourseReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "REVIEW", description = "강의평 관련 API")
@RestController
@RequestMapping("/api/v1/courses/{courseId}/reviews")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    // 강의평 목록 조회 API
    @Operation(summary = "강의평 목록 조회", description = "교수자 및 분반별 강의평을 조회하며 분반 필터링과 페이지네이션을 제공합니다.")
    @GetMapping
    public ApiResponse<CourseReviewListResponse> getCourseReviews(
            @Parameter(description = "과목 ID", example = "1")
            @PathVariable("courseId")
            Long courseId,

            @Parameter(description = "분반 ID", example = "1")
            @RequestParam(name = "sectionId", required = false)
            Long sectionId,

            @Parameter(description = "페이지 번호", example = "0")
            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @Parameter(description = "페이지당 조회 개수", example = "20")
            @RequestParam(name = "size", defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                courseReviewService.getCourseReviews(courseId, sectionId, page, size)
        );
    }
}
