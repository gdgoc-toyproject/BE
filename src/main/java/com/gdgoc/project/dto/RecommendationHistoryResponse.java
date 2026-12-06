package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class RecommendationHistoryResponse {
    private Long recommendationId;
    private Long profileId;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
