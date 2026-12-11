package com.gdgoc.project.client;

import com.gdgoc.project.dto.ai.AiAnalysisRequest;
import com.gdgoc.project.dto.ai.AiAnalysisResponse;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.SocketTimeoutException;

@Slf4j
@Component
public class CourseAnalysisClient {

    private final RestClient restClient;

    @Value("${ai.review.analyze-path}")
    private String analyzePath;

    public CourseAnalysisClient(
            @Qualifier("reviewAiRestClient") RestClient restClient
    ) {
        this.restClient = restClient;
    }

    public AiAnalysisResponse analyze(AiAnalysisRequest request) {
        try {
            ResponseEntity<AiAnalysisResponse> responseEntity = restClient
                    .post()
                    .uri(analyzePath)
                    .body(request)
                    .retrieve()
                    .toEntity(AiAnalysisResponse.class);

            logRateLimitHeaders(responseEntity.getHeaders());

            AiAnalysisResponse response = responseEntity.getBody();

            if (response == null || response.getAggregatedResults() == null) {
                throw new CustomException(ErrorCode.AI_SERVER_ERROR);
            }

            return response;

        } catch (RestClientResponseException e) {
            log.error("강의평 분석 AI HTTP 오류 - 상태 코드 : {}, 응답 본문 : {}",
                    e.getStatusCode(), e.getResponseBodyAsString());

            logRateLimitHeaders(e.getResponseHeaders());

            throw new CustomException(ErrorCode.AI_SERVER_ERROR);

        } catch (ResourceAccessException e) {
            log.error("강의평 분석 AI 연결 오류", e);

            Throwable cause = e.getMostSpecificCause();

            if (cause instanceof SocketTimeoutException) {
                throw new CustomException(ErrorCode.AI_SERVER_TIMEOUT);
            }

            throw new CustomException(ErrorCode.AI_SERVER_ERROR);

        } catch (RestClientException e) {
            log.error("강의평 분석 AI 응답 처리 오류", e);

            throw new CustomException(ErrorCode.AI_SERVER_ERROR);
        }
    }

    private void logRateLimitHeaders(HttpHeaders headers) {
        if (headers == null) {
            log.warn("강의평 분석 AI 응답 헤더 없음");
            return;
        }

        log.info(
                "강의평 분석 AI 사용량 - 전체 토큰 한도: {}, " +
                        "잔여 토큰: {}, 한도 복구 시간: {}, " +
                        "재시도 대기 시간: {}, AI 재시도 시간: {}",
                headers.getFirst("x-ratelimit-limit-tokens"),
                headers.getFirst("x-ratelimit-remaining-tokens"),
                headers.getFirst("x-ratelimit-reset-tokens"),
                headers.getFirst("retry-after"),
                headers.getFirst("x-ai-retry-in")
        );
    }
}