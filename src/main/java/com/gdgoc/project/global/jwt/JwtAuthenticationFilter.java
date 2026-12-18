package com.gdgoc.project.global.jwt;

import com.gdgoc.project.service.auth.LoginSessionService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    public static final String SESSION_ID_ATTRIBUTE = "unifit_session_id";
    private final JwtTokenProvider jwtTokenProvider;
    private final LoginSessionService loginSessionService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
            String token = resolveToken(request);

            if(token != null && !token.isBlank()) {
                try {
                    // JWT 검증 및 인증 정보 추출
                    JwtTokenProvider.AccessTokenClaims claims = jwtTokenProvider.parseAccessToken(token);

                    Long userId = claims.userId();
                    String sessionId = claims.sessionId();

                    // 로그인 세션 유효성 검사
                    if (!loginSessionService.isActive(sessionId, userId)
                    ) {
                        SecurityContextHolder.clearContext();
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                        return;
                    }

                    // 로그아웃 처리 등에 사용할 세션 ID 저장
                    request.setAttribute(SESSION_ID_ATTRIBUTE, sessionId);

                    // 인증 객체 생성
                    Authentication authentication = new UsernamePasswordAuthenticationToken(userId, null, List.of());

                    // Spring Security 인증 정보 등록
                    SecurityContext context = SecurityContextHolder.createEmptyContext();

                    context.setAuthentication(authentication);
                    SecurityContextHolder.setContext(context);

                } catch (JwtException | IllegalArgumentException e) {
                    // 인증 실패 처리
                    SecurityContextHolder.clearContext();
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }
            }

            filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {

        // Authorization 헤더 가져오기
        String bearerToken = request.getHeader("Authorization");

        // 헤더 존재 여부 및 Bearer 형식 확인
        if(bearerToken != null && bearerToken.startsWith("Bearer ")) {

            // 실제 JWT 추출
            return bearerToken.substring(7);
        }
        return null;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();

        return "POST".equals(request.getMethod()) && (path.equals(contextPath + "/api/v1/auth/refresh") ||
                path.equals(contextPath + "/api/v1/auth/logout"));
    }
}

