package com.gdgoc.project.global.oauth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.core.AuthenticationException;import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Value("${oauth.frontend-callback-url}")
    private String frontendCallbackUrl;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
    throws IOException {

        SecurityContextHolder.clearContext();

        if(request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }

        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");

        response.sendRedirect(frontendCallbackUrl + "#error=SOCIAL_LOGIN_FAILED");
    }
}
