package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RecommendationItemResponse {

    private Long recommendationItemId;
    private Long courseId;
    private String courseName;
    private Long sectionId;
    private Integer sectionNumber;
    private String professorName;
    private Long courseAnalysisId;
    private Integer matchScore;
    private Integer rankOrder;
    private String reason;
    private String caution;
}
