package com.gdgoc.project.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiAggregatedResult {

    @JsonProperty("analysis_scope")
    private String analysisScope;

    @JsonProperty("course_id")
    private Long courseId;

    @JsonProperty("section_id")
    private Long sectionId;

    @JsonProperty("professor_id")
    private Long professorId;

    @JsonProperty("review_count")
    private Long reviewCount;

    @JsonProperty("analyzed_review_count")
    private Long analyzedReviewCount;

    @JsonProperty("insufficient_data")
    private Boolean insufficientData;

    private Map<String, BigDecimal> scores;

    @JsonProperty("avoidance_counts")
    private Map<String, Integer> avoidanceCounts;

    private Map<String, Object> features;
}
