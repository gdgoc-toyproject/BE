package com.gdgoc.project.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AiRecommendationResponse (
        List<Recommendation> recommendations
) {
    public record Recommendation(
            @JsonProperty("course_id")
            Long courseId,

            @JsonProperty("section_id")
            Long sectionId,

            @JsonProperty("professor_id")
            Long professorId,

            Integer rank,

            @JsonProperty("match_score")
            BigDecimal matchScore,

            String reason,

            List<String> cautions
    ) {}
}
