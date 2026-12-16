package com.gdgoc.project.service;

import com.gdgoc.project.client.GoogleRevokeClient;
import com.gdgoc.project.client.KakaoUnlinkClient;
import com.gdgoc.project.entity.SocialAccount;
import com.gdgoc.project.repository.SocialAccountRepository;
import com.gdgoc.project.repository.UserWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserWithdrawalService {

    private final UserWithdrawalRepository userWithdrawalRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final KakaoUnlinkClient kakaoUnlinkClient;
    private final GoogleRevokeClient googleRevokeClient;
    private final OAuth2AuthorizedClientService authorizedClientService;

    // 구글 재인증이 필요한 경우
    public static class GoogleReauthenticationRequiredException extends RuntimeException {}

    // 회원탈퇴
    @Transactional
    public boolean withdraw(Long userId) {
        // 1. 사용자 잠금 및 존재 여부 확인
        if(!userWithdrawalRepository.lockUser(userId)) {
            return false;
        }

        // 2. 소셜 계정 회원번호 조회
        List<String> kakaoProviderIds = socialAccountRepository.findKakaoProviderIds(userId);
        List<String> googleProviderIds = socialAccountRepository.findGoogleProviderIds(userId);

        // 3. 구글 OAuth 토큰 사전 확인
        List<String> googleTokens = new ArrayList<>();

        for(String providerId : googleProviderIds) {
            googleTokens.add(getGoogleToken(providerId));
        }

        // 4. 구글 계정 연결 해제
        for(String token : googleTokens) {
            googleRevokeClient.revoke(token);
        }

        // 5. 카카오 계정 연결 해제
        for (String providerId : kakaoProviderIds) {
            kakaoUnlinkClient.unlink(providerId);
        }

        // 6. 회원 및 관련 데이터 삭제
        boolean deleted = userWithdrawalRepository.deleteAccount(userId);

        // 7. db 삭제 성공 후 OAuth 토큰 저장소 정리
        if(deleted) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

                @Override
                public void afterCommit() {
                    for(String providerId : googleProviderIds) {
                        authorizedClientService.removeAuthorizedClient("google", providerId);
                    }

                    for(String providerId : kakaoProviderIds) {
                        authorizedClientService.removeAuthorizedClient("kakao", providerId);
                    }
                }
            });
        }
        return deleted;
    }

    // 구글 연결 해제에 사용할 OAuth 토큰 조회
    private String getGoogleToken(String providerId) {
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient("google", providerId);

        // 서버 재시작 등으로 토큰이 존재하지 않는 경우
        if(authorizedClient == null) {
            throw new GoogleReauthenticationRequiredException();
        }

        // refresh token이 존재하면 우선 사용
        if(authorizedClient.getRefreshToken() != null) {
            return authorizedClient.getRefreshToken().getTokenValue();
        }

        // access token 만료 여부 확인
        Instant expiresAt = authorizedClient.getAccessToken().getExpiresAt();

        if(expiresAt == null || !expiresAt.isAfter(Instant.now())) {
            throw new GoogleReauthenticationRequiredException();
        }

        return authorizedClient.getAccessToken().getTokenValue();
    }
}
