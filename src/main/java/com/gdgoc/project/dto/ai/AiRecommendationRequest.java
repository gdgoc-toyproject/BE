package com.gdgoc.project.dto.ai;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record AiRecommendationRequest(
        @JsonProperty("user_id")
        Long userId,

        List<Answer> answers,

        @JsonProperty("importance_weights")
        List<ImportanceAnswer> importanceWeights,

        List<String> avoidances,

        @JsonProperty("nlp_response")
        Map<String, Object> nlpResponse
) {
    public record Answer(
            @JsonProperty("question_id")
            Integer questionId,

            Integer answer
    ) {}

    public record ImportanceAnswer(
            @JsonProperty("question_id")
            Integer questionId,

            Integer weight
    ) {}
}