package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationResponse {

    private Long recommendationId;
    private Long profileId;
    private String status;
    private List<RecommendationItemResponse> recommendations;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
