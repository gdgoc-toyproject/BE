package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class RecommendationItemResponse {

    private Long recommendationItemId;
    private Long courseId;
    private String courseName;
    private Long sectionId;
    private Integer sectionNumber;
    private Long professorId;
    private String professorName;
    private Long courseAnalysisId;
    private BigDecimal matchScore;
    private Integer rankOrder;
    private String reason;
    private List<String> cautions;
}
