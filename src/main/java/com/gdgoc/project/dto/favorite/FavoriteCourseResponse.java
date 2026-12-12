package com.gdgoc.project.dto.favorite;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class FavoriteCourseResponse {
    private Long favoriteId;
    private Long courseId;
    private String courseName;
    private Long sectionId;
    private Integer sectionNumber;
    private Long professorId;
    private String professorName;
    private Integer year;
    private Integer semester;
    private LocalDateTime createdAt;
}
