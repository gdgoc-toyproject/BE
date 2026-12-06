package com.gdgoc.project.controller;

import com.gdgoc.project.dto.CourseListResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "COURSE", description = "과목 및 분반 관련 API")
@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    // 과목 목록 및 검색 API
    @Operation(summary = "과목 목록 및 검색", description = "과목명 검색, 카테고리 필터링 및 페이지네이션을 제공합니다.")
    @GetMapping
    public ApiResponse<CourseListResponse> getCourses(
            @Parameter(description = "과목명 검색어", example = "심리학")
            @RequestParam(name = "keywdrd", required = false)
            String keyword,

            @Parameter(description = "교양 과목 분류", example = "사회과학")
            @RequestParam(name = "category", required = false)
            String category,

            @Parameter(description = "페이지 번호", example = "1")
            @RequestParam(name = "page", defaultValue = "1")
            int page,

            @Parameter(description = "페이지당 조회 개수", example = "20")
            @RequestParam(name = "size", defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                courseService.getCourses(keyword, category, page, size)
        );
    }
}
