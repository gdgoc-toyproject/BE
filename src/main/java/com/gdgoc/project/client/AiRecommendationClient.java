package com.gdgoc.project.client;

import com.gdgoc.project.dto.ai.AiRecommendationRequest;
import com.gdgoc.project.dto.ai.AiRecommendationResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class AiRecommendationClient {

    private final RestClient restClient;
    private final String recommendPath;

    public AiRecommendationClient(
            @Qualifier("recommendationAiRestClient")
            RestClient restClient,

            @Value("${ai.recommendation.recommend-path}")
            String recommendPath
    ) {
        this.restClient = restClient;
        this.recommendPath = recommendPath;
    }

    public AiRecommendationResponse recommend(AiRecommendationRequest request) {
        return restClient.post()
                .uri(recommendPath)
                .body(request)
                .retrieve()
                .body(AiRecommendationResponse.class);
    }
}
