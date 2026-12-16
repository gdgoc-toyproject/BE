package com.gdgoc.project.client;


import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.http.HttpClient;
import java.time.Duration;

@Component
public class GoogleRevokeClient {

    private final RestClient restClient;

    public GoogleRevokeClient() {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);

        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl("https://oauth2.googleapis.com")
                .requestFactory(requestFactory)
                .build();
    }

    // 구글 OAuth 토큰 폐기
    public void revoke(String token) {
        // 토큰 유효성 확인
        if(token == null || token.isBlank()) {
            throw new IllegalArgumentException("구글 OAuth 토큰이 존재하지 않습니다.");
        }

        // 요청 데이터 생성
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("token", token);

        try {
            // 구글 토큰 폐기 API 호출
            restClient.post()
                    .uri("/revoke")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            throw new IllegalStateException("구글 연결 해제 실패: HTTP " + e.getStatusCode().value());
        } catch (RestClientException e) {
            throw new IllegalStateException("구글 API 통신에 실패했습니다.");
        }
    }
}
