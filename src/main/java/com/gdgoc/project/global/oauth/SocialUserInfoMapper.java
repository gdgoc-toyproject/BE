package com.gdgoc.project.global.oauth;

import com.gdgoc.project.dto.auth.SocialUserInfo;
import com.gdgoc.project.entity.SocialProvider;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Component;

@Component
public class SocialUserInfoMapper {

    public SocialUserInfo map(OAuth2AuthenticationToken authentication) {
        String registrationId = authentication.getAuthorizedClientRegistrationId();

        return switch(registrationId) {
            case "google" -> mapGoogle(authentication);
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
}
