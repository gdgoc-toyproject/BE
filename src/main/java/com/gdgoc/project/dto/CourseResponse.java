package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CourseResponse {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String category;
    private Byte credits;
}
