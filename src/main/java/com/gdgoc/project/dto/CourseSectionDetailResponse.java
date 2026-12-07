package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CourseSectionDetailResponse {

    // 과목 정보
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String description;
    private String category;
    private Byte credits;

    // 분반 정보
    private Long sectionId;
    private Integer year;
    private Integer semester;
    private Integer sectionNumber;

    // 교수자 정보
    private Long professorId;
    private String professorName;
    private String department;

    // AI 분석 결과
    private CourseAnalysisResponse analysis;
}
