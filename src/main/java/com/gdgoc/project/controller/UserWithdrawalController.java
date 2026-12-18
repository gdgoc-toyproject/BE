package com.gdgoc.project.controller;

import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.auth.UserWithdrawalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Arrays;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class UserWithdrawalController {

    private final UserWithdrawalService userWithdrawalService;
    private static final String REFRESH_COOKIE_NAME = "refreshToken";

    @Value("${auth.refresh-cookie-secure:true}")
    private boolean refreshCookieSecure;

    @Value("${auth.cookie-allowed-origins:}")
    private String cookieAllowedOrigins;

    // 회원탈퇴
    @Operation(summary = "회원탈퇴", description = "현재 로그인한 회원의 정보와 관련 데이터를 삭제합니다.")
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> withdraw(
            @AuthenticationPrincipal Long userId,
            @RequestHeader(name = HttpHeaders.ORIGIN, required = false) String origin) {
        // 요청 출처 검증
        if(!isTrustedOrigin(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        // 인증 여부 확인
        if(userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        // 회원 및 관련 데이터 삭제
        boolean deleted;

        try {
            deleted = userWithdrawalService.withdraw(userId);
        } catch (UserWithdrawalService.GoogleReauthenticationRequiredException e
        ) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        if(!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        // refresh token 쿠키 삭제
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(Duration.ZERO)
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(null));
    }

    // 요청 출처 검증
    private boolean isTrustedOrigin(String origin) {
        if(origin == null || origin.isBlank() || "null".equals(origin)) {
            return false;
        }

        return Arrays.stream(cookieAllowedOrigins.split(","))
                .map(String::trim)
                .anyMatch(origin::equals);
    }
}
