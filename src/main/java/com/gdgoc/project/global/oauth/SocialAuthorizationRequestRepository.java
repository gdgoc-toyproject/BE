package com.gdgoc.project.global.oauth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.stereotype.Component;

@Component
public class SocialAuthorizationRequestRepository implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {
    public static final String CHALLENGE_ATTRIBUTE = "unifit_code_challenge";
    private final HttpSessionOAuth2AuthorizationRequestRepository delegate = new HttpSessionOAuth2AuthorizationRequestRepository();

    // 인증 요청 조회
    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        return delegate.loadAuthorizationRequest(request);
    }

    // 인증 요청 저장
    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest, HttpServletRequest request, HttpServletResponse response) {
        if(authorizationRequest == null) {
            delegate.saveAuthorizationRequest(null, request, response);
            return;
        }

        String challenge = request.getParameter("app_challenge");

        if(challenge == null || !challenge.matches("[A-Za-z0-9_-]{43}")) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_request"));
        }

        OAuth2AuthorizationRequest updatedRequest = OAuth2AuthorizationRequest.from(authorizationRequest)
                .attributes(attributes -> attributes.put(CHALLENGE_ATTRIBUTE, challenge))
                .build();

        delegate.saveAuthorizationRequest(updatedRequest, request, response);
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request, HttpServletResponse response) {
        OAuth2AuthorizationRequest authorizationRequest = delegate.removeAuthorizationRequest(request, response);

        if(authorizationRequest != null) {
            request.setAttribute(CHALLENGE_ATTRIBUTE, authorizationRequest.getAttribute(CHALLENGE_ATTRIBUTE));
        }
        return authorizationRequest;
    }
}



