package com.gdgoc.project.controller;

import com.gdgoc.project.dto.favorite.FavoriteCourseResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.FavoriteCourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "FAVORITE COURSE", description = "관심 과목 관련 API")
@RestController
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
@RequestMapping("/api/v1/users/me/favorites")
public class FavoriteCourseController {

    private final FavoriteCourseService favoriteCourseService;

    @Operation(summary = "관심 과목 추가", description = "선택한 분반을 관심 과목에 추가합니다.")
    @PostMapping("/{sectionId}")
    public ApiResponse<FavoriteCourseResponse> addFavorites(@AuthenticationPrincipal Long userId, @PathVariable Long sectionId) {
        return ApiResponse.success(favoriteCourseService.addFavorite(userId, sectionId));
    }

    @Operation(summary = "관심 과목 목록 조회", description = "등록한 관심 과목의 목록을 볼 수 있습니다.")
    @GetMapping
    public ApiResponse<List<FavoriteCourseResponse>> getFavorites(@AuthenticationPrincipal Long userId) {
        return ApiResponse.success(favoriteCourseService.getFavorites(userId));
    }

    @Operation(summary = "관심 과목 삭제", description = "등록한 관심 과목을 삭제합니다.")
    @DeleteMapping("/{sectionId}")
    public ApiResponse<Void> deleteFavorites(@AuthenticationPrincipal Long userId, @PathVariable Long sectionId) {
        favoriteCourseService.deleteFavorite(userId, sectionId);
        return ApiResponse.success(null);
    }


}
