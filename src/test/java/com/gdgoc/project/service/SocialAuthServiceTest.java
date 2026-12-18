package com.gdgoc.project.service;

import com.gdgoc.project.entity.SocialAccount;
import com.gdgoc.project.entity.SocialProvider;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.repository.SocialAccountRepository;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.socialLogin.SocialAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import static org.mockito.Mockito.*;


class SocialAuthServiceTest {

    private UserRepository userRepository;
    private SocialAccountRepository socialAccountRepository;
    private SocialAuthService socialAuthService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        socialAccountRepository = mock(SocialAccountRepository.class);

        socialAuthService = new SocialAuthService(userRepository, socialAccountRepository);
    }

    // 1. 신규 회원가입
    @Test
    void registerNewSocialUser() {
        when(socialAccountRepository.findByProviderAndProviderId(SocialProvider.KAKAO, "12345")).thenReturn(Optional.empty());
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);

        User savedUser = mock(User.class);

        when(savedUser.getUserId()).thenReturn(10L);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        Long result = socialAuthService.loginOrRegister(SocialProvider.KAKAO, "12345", "test@example.com", true, "테스트회원");

        assertEquals(10L, result);

        verify(userRepository, times(1)).save(any(User.class));

        verify(socialAccountRepository, times(1)).save(any(SocialAccount.class));
    }

    // 2. 기존 회원 소셜 로그인
    @Test
    void loginExistingSocialUser() {
        User user = mock(User.class);
        SocialAccount account = mock(SocialAccount.class);

        when(user.getUserId()).thenReturn(10L);
        when(account.getUser()).thenReturn(user);

        when(socialAccountRepository.findByProviderAndProviderId(SocialProvider.KAKAO, "12345")).thenReturn(Optional.of(account));

        Long result = socialAuthService.loginOrRegister(SocialProvider.KAKAO, "12345", "test@example.com", true, "테스트회원");

        assertEquals(10L, result);

        verify(userRepository, never()).save(any(User.class));
        verify(socialAccountRepository, never()).save(any(SocialAccount.class));
    }

    // 이메일 누락
    @Test
    void rejectMissingEmail() {
        assertThrows(CustomException.class, () -> socialAuthService.loginOrRegister(SocialProvider.KAKAO, "12345", null, false, "테스트회원"));
        verify(userRepository, never()).save(any(User.class));
    }

    // 인증되지 않은 이메일
    @Test
    void rejectUnverifiedEmail() {
        assertThrows(CustomException.class, () -> socialAuthService.loginOrRegister(SocialProvider.KAKAO, "12345", "test@example.com", false, "테스트회원"));
        verify(userRepository, never())
                .save(any(User.class));
    }

    // 5. 이메일 중복 가입 방지
    @Test
    void rejectDuplicateEmail() {

        when(socialAccountRepository.findByProviderAndProviderId(
                SocialProvider.KAKAO, "12345"
        )).thenReturn(Optional.empty());

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(CustomException.class, () ->
                socialAuthService.loginOrRegister(
                        SocialProvider.KAKAO,
                        "12345",
                        "test@example.com",
                        true,
                        "테스트회원"
                )
        );

        verify(userRepository, never())
                .save(any(User.class));

        verify(socialAccountRepository, never())
                .save(any(SocialAccount.class));
    }

    // 6. 잘못된 소셜 회원 ID
    @Test
    void rejectInvalidProviderId() {

        assertThrows(CustomException.class, () ->
                socialAuthService.loginOrRegister(
                        SocialProvider.KAKAO,
                        "",
                        "test@example.com",
                        true,
                        "테스트회원"
                )
        );

        verify(userRepository, never())
                .save(any(User.class));
    }
}
