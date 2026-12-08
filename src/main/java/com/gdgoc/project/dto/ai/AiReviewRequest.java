package com.gdgoc.project.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AiReviewRequest {

    @JsonProperty("review_id")
    private String reviewId;

    @JsonProperty("course_id")
    private Long courseId;

    @JsonProperty("section_id")
    private Long sectionId;

    @JsonProperty("professor_id")
    private Long professorId;

    private String content;
}
