package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class CourseDetailResponse {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String description;
    private String category;
    private Byte credits;
    private BigDecimal averageRating;
    private Long reviewCount;
}
