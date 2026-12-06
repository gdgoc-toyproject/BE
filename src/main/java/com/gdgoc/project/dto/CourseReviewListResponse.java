package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CourseReviewListResponse {
    private List<CourseReviewResponse> reviews;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
