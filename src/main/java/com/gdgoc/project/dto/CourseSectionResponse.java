package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CourseSectionResponse {
    private Long sectionId;
    private Long courseId;
    private Long professorId;
    private String professorName;
    private Integer year;
    private Integer semester;
    private Integer sectionNumber;
}
