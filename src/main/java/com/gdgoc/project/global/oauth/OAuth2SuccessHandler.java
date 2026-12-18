package com.gdgoc.project.global.oauth;

import com.gdgoc.project.dto.auth.SocialUserInfo;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.service.socialLogin.SocialAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import com.gdgoc.project.service.socialLogin.SocialLoginCodeService;
import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final SocialUserInfoMapper socialUserInfoMapper;
    private final SocialAuthService socialAuthService;
    private final SocialLoginCodeService socialLoginCodeService;

    @Value("${oauth.frontend-callback-url}")
    private String frontendCallbackUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
    throws IOException {
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json;charset=UTF-8");

        try {
            // OAuth 인증 객체 확인
            if(!(authentication instanceof OAuth2AuthenticationToken oauth2Token)) {
//                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                response.getWriter().write("{\"success\":false,\"message\":\"LOGIN_FAILED\"}");
                writeFailureResponse(response);
                return;
            }

            // 최초 로그인 요청에 저장된 challenge 조회
            String codeChallenge = (String) request.getAttribute(SocialAuthorizationRequestRepository.CHALLENGE_ATTRIBUTE);

            if(codeChallenge == null || !codeChallenge.matches("[A-Za-z0-9_-]{43}")) {
                writeFailureResponse(response);
                return;
            }

            // 소셜 사용자 정보 변환
            SocialUserInfo userInfo = socialUserInfoMapper.map(oauth2Token);

            // 기존 회원 조회 또는 신규 회원 생성
            Long userId = socialAuthService.loginOrRegister(userInfo.provider(), userInfo.providerId(), userInfo.email(), userInfo.emailVerified(), userInfo.nickname());

            // 일회용 인증 코드 발급
            String code = socialLoginCodeService.issue(userId, codeChallenge);

            // 프론트엔드로 일회용 인증 코드 전달
            response.setHeader("Referrer-Policy", "no-referrer");
            response.sendRedirect(frontendCallbackUrl + "#code=" + code);
        } catch (CustomException e) {
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            response.getWriter().write("{\"success\":false,\"message\":\"SOCIAL_LOGIN_FAILED\"}");
            writeFailureResponse(response);
        } finally {
            SecurityContextHolder.clearContext();

            if(request.getSession(false) != null) {
                request.getSession(false).invalidate();
            }
        }
    }

    private void writeFailureResponse(HttpServletResponse response) throws IOException {
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("Referrer-Policy", "no-referrer");

        response.sendRedirect(frontendCallbackUrl + "#error=SOCIAL_LOGIN_FAILED");
    }
}
