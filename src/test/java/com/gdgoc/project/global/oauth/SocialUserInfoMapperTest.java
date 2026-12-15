package com.gdgoc.project.global.oauth;

import com.gdgoc.project.dto.auth.SocialUserInfo;
import com.gdgoc.project.entity.SocialProvider;
import com.gdgoc.project.global.exception.CustomException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

class SocialUserInfoMapperTest {

    private final SocialUserInfoMapper mapper = new SocialUserInfoMapper();

    @Test
    void mapKakaoSuccess() {
        // 테스트 데이터 준비
        Map<String, Object> attributes = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "email", "test@example.com",
                        "is_email_verified", true,
                        "is_email_valid", true,
                        "profile", Map.of(
                                "nickname", "테스트회원"
                        )
                )
        );

        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "id"
        );

        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "kakao");

        // 실제 테스트할 메서드 실행
        SocialUserInfo result = mapper.map(authentication);

        // 예상 결과와 실제 결과 비교
        assertEquals(SocialProvider.KAKAO, result.provider());
        assertEquals("123456789", result.providerId());
        assertEquals("test@example.com", result.email());
        assertEquals(true, result.emailVerified());
        assertEquals("테스트회원", result.nickname());
    }

    // 카카오 이메일 정보가 없는 경우
    @Test
    void mapKakaoWithoutEmail() {
        // 테스트 데이터 준비
        Map<String, Object> attributes = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "profile", Map.of(
                                "nickname", "테스트회원"
                        )
                )
        );

        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "id"
        );

        OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "kakao");

        SocialUserInfo result = mapper.map(authentication);

        assertEquals(SocialProvider.KAKAO, result.provider());
        assertEquals("123456789", result.providerId());
        assertNull(result.email());
        assertFalse(result.emailVerified());
        assertEquals("테스트회원", result.nickname());
    }

    @Test
    void mapKakaoWithUnverifiedEmail() {
        Map<String, Object> attributes = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "email", "test@example.com",
                        "is_email_verified", false,
                        "is_email_valid", true
                )
        );

        SocialUserInfo result = mapper.map(createKakaoAuthentication(attributes));
        assertEquals("test@example.com", result.email());
        assertFalse(result.emailVerified());
    }

    @Test
    void mapKakaoWithInvalidEmail() {
        Map<String, Object> attributes = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "email", "test@example.com",
                        "is_email_verified", true,
                        "is_email_valid", false
                )
        );

        SocialUserInfo result = mapper.map(
                createKakaoAuthentication(attributes)
        );

        assertFalse(result.emailVerified());
    }

    @Test
    void mapKakaoWithoutNickname() {
        Map<String, Object> attributes = Map.of(
                "id", 123456789L,
                "kakao_account", Map.of(
                        "email", "test@example.com",
                        "is_email_verified", true,
                        "is_email_valid", true
                )
        );

        SocialUserInfo result = mapper.map(
                createKakaoAuthentication(attributes)
        );

        assertNull(result.nickname());
        assertTrue(result.emailVerified());
    }


    @Test
    void mapKakaoWithInvalidId() {
        Map<String, Object> attributes = Map.of(
                "id", "invalid-id"
        );

        assertThrows(
                CustomException.class,
                () -> mapper.map(
                        createKakaoAuthentication(attributes)
                )
        );
    }

    private OAuth2AuthenticationToken createKakaoAuthentication(
            Map<String, Object> attributes
    ) {
        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                attributes,
                "id"
        );

        return new OAuth2AuthenticationToken(
                principal,
                principal.getAuthorities(),
                "kakao"
        );
    }

    @Test
    void mapGoogleSuccess() {
        OidcIdToken idToken = new OidcIdToken(
                "test-id-token",
                Instant.now(),
                Instant.now().plusSeconds(3600),
                Map.of(
                        "sub", "google-12345",
                        "email", "google@example.com",
                        "email_verified", true,
                        "name", "구글테스트회원"
                )
        );

        DefaultOidcUser principal = new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                idToken
        );

        OAuth2AuthenticationToken authentication =
                new OAuth2AuthenticationToken(
                        principal,
                        principal.getAuthorities(),
                        "google"
                );

        SocialUserInfo result = mapper.map(authentication);

        assertEquals(SocialProvider.GOOGLE, result.provider());
        assertEquals("google-12345", result.providerId());
        assertEquals("google@example.com", result.email());
        assertTrue(result.emailVerified());
        assertEquals("구글테스트회원", result.nickname());
    }

    @Test
    void mapUnsupportedProvider() {
        DefaultOAuth2User principal = new DefaultOAuth2User(
                List.of(new SimpleGrantedAuthority("ROLE_USER")),
                Map.of("id", 123456789L),
                "id"
        );

        OAuth2AuthenticationToken authentication =
                new OAuth2AuthenticationToken(
                        principal,
                        principal.getAuthorities(),
                        "unsupported"
                );

        assertThrows(
                CustomException.class,
                () -> mapper.map(authentication)
        );
    }
}
