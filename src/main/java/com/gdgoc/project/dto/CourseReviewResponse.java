package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CourseReviewResponse {
    private Long reviewId;
    private Long courseId;
    private Long sectionId;
    private Long professorId;
    private String professorName;
    private String content;
    private BigDecimal rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
