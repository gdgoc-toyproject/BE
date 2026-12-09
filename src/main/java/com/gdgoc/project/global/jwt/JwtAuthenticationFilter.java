package com.gdgoc.project.global.jwt;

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

import static org.apache.naming.SelectorContext.prefix;

@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
            String token = resolveToken(request);

            if(token != null && !token.isBlank()) {
                try {
                    // JWT 검증 및 사용자 ID 추출
                    Long userId = jwtTokenProvider.getUserId(token);

                    // 인증 객체 생성
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            List.of()
                    );

                    // 인증 정보를 담을 공간 생성
                    SecurityContext context = SecurityContextHolder.createEmptyContext();

                    //인증 정보 저장
                    context.setAuthentication(authentication);

                    // Spring Security에 등록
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
}

