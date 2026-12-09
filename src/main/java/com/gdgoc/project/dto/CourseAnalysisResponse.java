package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class CourseAnalysisResponse {

    private Long courseAnalysisId;
    private Long courseId;
    private Long sectionId;
    private Long professorId;

    private String analysisScope;

    private Long reviewCount;
    private Long analyzedReviewCount;
    private Boolean insufficientData;

    private Map<String, BigDecimal> scores;
    private Map<String, Integer> avoidanceCounts;
    private Map<String, Object> featureStatics;

    private LocalDateTime analyzedAt;
}
