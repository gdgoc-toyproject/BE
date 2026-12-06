package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class CourseListResponse {
    private List<CourseResponse> courses;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
