package com.gdgoc.project.dto;

public record RecommendationRequest (
        Long userId,
        Long profileId
) {}
