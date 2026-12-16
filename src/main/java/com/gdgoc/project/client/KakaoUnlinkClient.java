package com.gdgoc.project.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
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
public class KakaoUnlinkClient {

    private final RestClient restClient;
    private final String adminKey;

    public KakaoUnlinkClient(@Value("${kakao.admin-key:}") String adminKey) {
        this.adminKey = adminKey;

        // HTTP 연결 제한 시간 설정
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);

        // 응답 제한 시간 설정
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = RestClient.builder()
                .baseUrl("https://kapi.kakao.com")
                .requestFactory(requestFactory)
                .build();
    }

    // 카카오 연결 해제 응답
    public record UnlinkResponse(Long id) {}

    // 카카오 오류 응답
    public record KakaoErrorResponse(Integer code, String msg) {}

    // 카카오 계정 연결 해제
    public void unlink(String providerId) {
        // 어드민 키 설정 확인
        if(adminKey == null || adminKey.isBlank()) {
            throw new IllegalStateException("카카오 어드민 키가 설정되지 않았습니다.");
        }

        // 카카오 회원번호 검증
        long kakaoUserId;

        try {
            kakaoUserId = Long.parseLong(providerId);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("유효하지 않은 카카오 회원번호입니다.");
        }

        if(kakaoUserId <= 0) {
            throw new IllegalArgumentException("유효하지 않은 카카오 회원번호입니다.");
        }

        //요청 데이터 생성
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();

        form.add("target_id_type", "user_id");
        form.add("target_id", String.valueOf(kakaoUserId));

        try {
            // 카카오 연결 해제 API 호출
            UnlinkResponse response = restClient.post()
                    .uri("/v1/user/unlink")
                    .header(HttpHeaders.AUTHORIZATION, "KakaoAK " + adminKey)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(UnlinkResponse.class);

            // 연결 해제 응답 검증
            if(response == null || response.id() == null || response.id() != kakaoUserId) {
                throw new IllegalStateException("카카오 연결 해제 응답이 올바르지 않습니다.");
            }
        } catch(RestClientResponseException e) {
            // 이미 연결 해제된 사용자는 정상 처리
            if(isAlreadyUnlinked(e)) {
                return;
            }

            throw new IllegalStateException("카카오 연결 해제 실패: HTTP" + e.getStatusCode().value());
        } catch(RestClientException e) {
            throw new IllegalStateException("카카오 API 통신에 실패했습니다.");
        }
    }

    // 이미 연결이 해제된 사용자인지 확인
    private boolean isAlreadyUnlinked(RestClientResponseException e) {
        if(e.getStatusCode().value() != 400) {
            return false;
        }

        try {
            KakaoErrorResponse error = e.getResponseBodyAs(KakaoErrorResponse.class);
            return error != null && Integer.valueOf(-101).equals(error.code());
        } catch (RuntimeException ex){
            return false;
        }
    }
}
