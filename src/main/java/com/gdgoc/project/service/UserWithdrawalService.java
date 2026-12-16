package com.gdgoc.project.service;

import com.gdgoc.project.client.KakaoUnlinkClient;
import com.gdgoc.project.entity.SocialAccount;
import com.gdgoc.project.repository.SocialAccountRepository;
import com.gdgoc.project.repository.UserWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserWithdrawalService {

    private final UserWithdrawalRepository userWithdrawalRepository;
    private final SocialAccountRepository socialAccountRepository;
    private final KakaoUnlinkClient kakaoUnlinkClient;

    // 회원탈퇴
    @Transactional
    public boolean withdraw(Long userId) {
        // 1. 사용자 잠금 및 존재 여부 확인
        if(!userWithdrawalRepository.lockUser(userId)) {
            return false;
        }

        // 2. 카카오 회원번호 조회
        List<String> kakaoProviderIds = socialAccountRepository.findKakaoProviderIds(userId);

        // 3. 카카오 계정 연결 해제
        for (String providerId : kakaoProviderIds) {
            kakaoUnlinkClient.unlink(providerId);
        }

        // 4. 회원 및 관련 데이터 삭제
        return userWithdrawalRepository.deleteAccount(userId);

    }
}
