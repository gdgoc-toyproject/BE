package com.gdgoc.project.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class AiAnalysisRequest {
    private List<AiReviewRequest> reviews;
}
