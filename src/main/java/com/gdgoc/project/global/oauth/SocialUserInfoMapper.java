package com.gdgoc.project.global.oauth;

import com.gdgoc.project.dto.auth.SocialUserInfo;
import com.gdgoc.project.entity.SocialProvider;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class SocialUserInfoMapper {

    public SocialUserInfo map(OAuth2AuthenticationToken authentication) {
        String registrationId = authentication.getAuthorizedClientRegistrationId();

        return switch(registrationId) {
            case "google" -> mapGoogle(authentication);
            case "kakao" -> mapKakao(authentication);
            default -> throw new CustomException(ErrorCode.SOCIAL_LOGIN_FAILED);
        };
    }

    // 구글 사용자 정보 변환
    private SocialUserInfo mapGoogle(OAuth2AuthenticationToken authentication) {
        if(!(authentication.getPrincipal() instanceof OidcUser user)) {
            throw new CustomException(ErrorCode.SOCIAL_LOGIN_FAILED);
        }

        return new SocialUserInfo(SocialProvider.GOOGLE, user.getSubject(), user.getEmail(), Boolean.TRUE.equals(user.getEmailVerified()), user.getFullName());
    }

    // 카카오 사용자 정보 변환
    private SocialUserInfo mapKakao(OAuth2AuthenticationToken authentication) {
        Map<String, Object> attributes = authentication.getPrincipal().getAttributes();
        Object id = attributes.get("id");
        if(!(id instanceof Number)) {
            throw new CustomException(ErrorCode.SOCIAL_LOGIN_FAILED);
        }

        String providerId = id.toString();

        Map<?, ?> kakaoAccount = attributes.get("kakao_account") instanceof Map<?, ?> account ? account : Map.of();
        Map<?, ?> profile = kakaoAccount.get("profile") instanceof Map<?, ?> profileMap ? profileMap : Map.of();

        String email = kakaoAccount.get("email") instanceof String value ? value : null;
        boolean emailVerified = Boolean.TRUE.equals(kakaoAccount.get("is_email_verified"))
                && Boolean.TRUE.equals(kakaoAccount.get("is_email_valid"));
        String nickname = profile.get("nickname") instanceof String value ? value : null;
        return new SocialUserInfo(SocialProvider.KAKAO, providerId, email, emailVerified, nickname);
    }
}
