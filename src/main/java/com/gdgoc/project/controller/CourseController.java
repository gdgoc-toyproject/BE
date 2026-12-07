package com.gdgoc.project.controller;

import com.gdgoc.project.dto.CourseDetailResponse;
import com.gdgoc.project.dto.CourseListResponse;
import com.gdgoc.project.dto.CourseSectionResponse;
import com.gdgoc.project.entity.CourseSection;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import com.gdgoc.project.dto.CourseSectionDetailResponse;
import java.util.List;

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
            @RequestParam(name = "keyword", required = false)
            String keyword,

            @Parameter(description = "교양 과목 분류", example = "사회과학")
            @RequestParam(name = "category", required = false)
            String category,

            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @Parameter(description = "페이지당 조회 개수", example = "20")
            @RequestParam(name = "size", defaultValue = "20")
            int size
    ) {
        return ApiResponse.success(
                courseService.getCourses(keyword, category, page, size)
        );
    }

    // 과목 상세 조회 API
    @Operation(summary = "과목 상세 조회", description = "과목의 상세 정보와 평균 평점, 리뷰 개수를 조회합니다.")
    @GetMapping("/{courseId}")
    public ApiResponse<CourseDetailResponse> getCourseDetail(
            @Parameter(description = "과목 ID", example = "1")
            @PathVariable("courseId") Long courseId
    ) {
        return ApiResponse.success(
                courseService.getCourseDetail(courseId)
        );
    }

    // 과목별 분반 목록 조회 API
    @Operation(summary = "과목별 분반 목록 조회", description = "특정 과목의 분반 목록을 조회하며 연도 및 학기별 필터링을 제공합니다.")
    @GetMapping("/{courseId}/sections")
    public ApiResponse<List<CourseSectionResponse>> getCourseSections(
            @Parameter(description = "과목 ID", example = "1")
            @PathVariable("courseId")
            Long courseId,

            @Parameter(description = "개설 연도", example = "2026")
            @RequestParam(name = "year", required = false)
            Integer year,

            @Parameter(description = "개설 학기", example = "2")
            @RequestParam(name = "semester", required = false)
            Integer semester
    ) {
        return ApiResponse.success(
                courseService.getCourseSections(courseId, year, semester));
    }

    // 분반 상세 조회 API
    @Operation(summary = "분반 상세 조회", description = "특정 과목의 분반 상세 정보와 교수자 정보, AI 강의평 분석 결과를 조회합니다.")
    @GetMapping("/{courseId}/sections/{sectionId}")
    public ApiResponse<CourseSectionDetailResponse> getSectionDetail(
            @Parameter(description = "과목 ID", example = "101")
            @PathVariable("courseId") Long courseId,

            @Parameter(description = "분반 ID", example = "1")
            @PathVariable("sectionId") Long sectionId
    ) {
        return ApiResponse.success(courseService.getSectionDetail(courseId, sectionId));
    }
}
