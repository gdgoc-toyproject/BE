package com.gdgoc.project.global.oauth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.core.AuthenticationException;import java.io.IOException;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception)
    throws IOException {
        SecurityContextHolder.clearContext();

        if(request.getSession(false) != null) {
            request.getSession(false).invalidate();
        }

        response.setHeader("Cache-Control", "no-store");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        response.getWriter().write(
                """
        {
            "success": false,
            "code": "SOCIAL_LOGIN_FAILED",
            "message": "소셜 로그인에 실패했습니다. 다시 시도해 주세요."
        }
        """
        );
    }
}
