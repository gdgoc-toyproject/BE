package com.gdgoc.project.service;

import com.gdgoc.project.entity.SocialAccount;
import com.gdgoc.project.entity.SocialProvider;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.SocialAccountRepository;
import com.gdgoc.project.repository.UserRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocialAuthService {

    private final UserRepository userRepository;
    private final SocialAccountRepository socialAccountRepository;

    @Transactional
    public Long loginOrRegister(SocialProvider provider, String providerId, String email, boolean emailVerified, String nickname) {
        // 소셜 계정 식별 정보 검증
        if(provider == null || providerId == null || providerId.isBlank() || providerId.length() > 255) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }

        // 기존 소셜 회원 조회
        Optional<SocialAccount> existingAccount = socialAccountRepository.findByProviderAndProviderId(provider, providerId);

        // 기존 회원이면 userId 반환
        if(existingAccount.isPresent()) {
            return existingAccount.get().getUser().getUserId();
        }

        // 신규 회원 이메일 검증
        if(!emailVerified || email == null || email.isBlank()) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        // 이메일 정규화
        email = email.trim().toLowerCase(Locale.ROOT);

        if(email.length() > 255 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        // 기존 회원과 이메일 중복 확인
        if(userRepository.existsByEmail(email)) {
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        }

        // 닉네임 검증
        if(nickname == null || nickname.isBlank() || nickname.trim().length() > 50 ) {
            nickname = "UNI:FIT 사용자";
        } else {
            nickname = nickname.trim();
        }

        // 신규 회원 생성 및 저장
        User user = User.createSocial(email, nickname);
        User savedUser = userRepository.save(user);

        // 소셜 계정 생성 및 저장
        SocialAccount socialAccount = SocialAccount.create(savedUser, provider, providerId);

        socialAccountRepository.save(socialAccount);

        return savedUser.getUserId();
    }
}
