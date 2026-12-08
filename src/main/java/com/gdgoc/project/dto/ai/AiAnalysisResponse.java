package com.gdgoc.project.dto.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Getter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AiAnalysisResponse {

    private String message;

    @JsonProperty("analysis_results")
    private List<Map<String, Object>> analysisResults;

    @JsonProperty("aggregated_results")
    private List<AiAggregatedResult> aggregatedResults;

    @JsonProperty("correction_logs")
    private List<String> correctionLogs;
}
