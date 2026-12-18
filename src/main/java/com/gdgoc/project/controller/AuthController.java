package com.gdgoc.project.controller;

import com.gdgoc.project.dto.auth.*;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.global.jwt.JwtTokenProvider;
import com.gdgoc.project.service.auth.AuthService;
import com.gdgoc.project.service.auth.LoginSessionService;
import com.gdgoc.project.service.auth.RefreshTokenService;
import io.jsonwebtoken.JwtException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

@Tag(name = "AUTH", description = "회원가입 및 로그인 API")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final LoginSessionService loginSessionService;
    private static final String REFRESH_COOKIE_NAME = "refreshToken";
    private final RefreshTokenService refreshTokenService;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${auth.refresh-cookie-secure:true}")
    private boolean refreshCookieSecure;

    @Value("${auth.cookie-allowed-origins:}")
    private String cookieAllowedOrigins;

    // 회원가입
    @SecurityRequirement
    @Operation(summary = "회원가입", description = "신규 사용자 계정을 생성합니다.")
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@RequestBody SignupRequest request) {
        SignupResponse response = authService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    // 로그인
//    @SecurityRequirement
//    @Operation(summary = "로그인", description = "회원가입한 사용자가 로그인합니다.")
//    @PostMapping("/login")
//    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
//        LoginResponse response = authService.login(request);
//
//        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(response));
//    }

    @SecurityRequirement
    @Operation(
            summary = "로그인",
            description = "회원가입한 사용자가 로그인합니다."
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @RequestBody LoginRequest request, @RequestHeader(name = HttpHeaders.ORIGIN, required = false) String origin)
    {
        // 요청 출처 검증
        if(!isTrustedOrigin(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        AuthService.LoginResult result = authService.login(request);

        return buildLoginResponse(result);
    }

    // 소셜 로그인 인증 코드 교환
//    @SecurityRequirement
//    @Operation(summary = "소셜 로그인 인증 코드 교환", description = "일회용 인증 코드를 JWT로 교환합니다.")
//    @PostMapping("/social/exchange")
//    public ResponseEntity<ApiResponse<LoginResponse>> exchangeSocialCode(@RequestBody SocialLoginExchangeRequest request) {
//        LoginResponse response = authService.exchangeSocialCode(request);
//        return ResponseEntity.ok()
//                .cacheControl(CacheControl.noStore())
//                .body(ApiResponse.success(response));
//    }
    @SecurityRequirement
    @Operation(
            summary = "소셜 로그인 인증 코드 교환",
            description = "일회용 인증 코드를 JWT로 교환합니다."
    )
    @PostMapping("/social/exchange")
    public ResponseEntity<ApiResponse<LoginResponse>>
    exchangeSocialCode(
            @RequestBody SocialLoginExchangeRequest request, @RequestHeader(name = HttpHeaders.ORIGIN, required = false) String origin
    ) {
        // 요청 출처 검증
        if(!isTrustedOrigin(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        AuthService.LoginResult result = authService.exchangeSocialCode(request);
        return buildLoginResponse(result);
    }

    // 로그아웃
//    @Operation(summary = "로그아웃", description = "현재 로그인 세션을 폐기합니다.")
//    @PostMapping("/logout")
//    public ResponseEntity<ApiResponse<Void>> logout(@AuthenticationPrincipal Long userId, @RequestAttribute(JwtAuthenticationFilter.SESSION_ID_ATTRIBUTE) String sessionId) {
//        loginSessionService.revokeSession(sessionId, userId);
//
//        return ResponseEntity.ok()
//                .cacheControl(CacheControl.noStore())
//                .body(ApiResponse.success(null));
//    }
    @SecurityRequirement(name = "bearerAuth")
    @Operation(
            summary = "로그아웃",
            description = "로그인 세션을 폐기하고 Refresh Token 쿠키를 삭제합니다. Access Token이 만료된 경우에도 Refresh Token으로 로그아웃할 수 있습니다."
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader(name = HttpHeaders.AUTHORIZATION, required = false) String authorization, @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken, @RequestHeader(name = HttpHeaders.ORIGIN, required = false) String origin) {
        // 요청 출처 검증
        if(!isTrustedOrigin(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        // access token을 통한 세션 폐기
        revokeByAccessToken(authorization);

        // refresh token을 통한 세션 폐기
        refreshTokenService.revokeByRefreshToken(refreshToken);

        // refresh token 쿠키 삭제
        ResponseCookie cookie = createRefreshCookie(null);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(null));
    }

    // access token을 이용한 로그인 세션 폐기
    private void revokeByAccessToken(String authorization) {
        if(authorization == null || !authorization.startsWith("Bearer ")) {
            return;
        }
        String accessToken = authorization.substring(7);
        JwtTokenProvider.AccessTokenClaims claims;
        try {
            claims = jwtTokenProvider.parseAccessToken(accessToken);
        } catch (JwtException | IllegalArgumentException e) {
            // 만료되거나 유효하지 않은 access token은 건너뜀
            return;
        }

        loginSessionService.revokeSession(claims.sessionId(), claims.userId());
    }

    // 로그인 응답 및 refresh token 쿠키 설정
    private ResponseEntity<ApiResponse<LoginResponse>> buildLoginResponse(AuthService.LoginResult result) {
        ResponseCookie cookie = createRefreshCookie(result.refreshToken());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(result.response()));
    }

    // refresh token 쿠키 생성
//    private ResponseCookie createRefreshCookie(String refreshToken) {
//        boolean hasToken = refreshToken != null;
//
//        return ResponseCookie.from(REFRESH_COOKIE_NAME, hasToken ? refreshToken : "")
//                .httpOnly(true)
//                .secure(refreshCookieSecure)
//                .sameSite("Lax")
//                .path("/api/v1/auth")
//                .maxAge(
//                        hasToken
//                                ? Duration.ofDays(14)
//                                : Duration.ZERO
//                )
//                .build();
//    }

    // 최초 로그인 및 쿠키 삭제
    private ResponseCookie createRefreshCookie(String refreshToken) {
        return createRefreshCookie(refreshToken, refreshToken == null ? Duration.ZERO : Duration.ofDays(14));
    }

    // 유효기간을 지정하여 쿠키 생성
    private ResponseCookie createRefreshCookie(String refreshToken, Duration maxAge) {
        boolean hasToken = refreshToken != null;

        return ResponseCookie.from(REFRESH_COOKIE_NAME, hasToken ? refreshToken : "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("None")
                .path("/api/v1/auth")
                .maxAge(!hasToken || maxAge.isNegative()
                                    ? Duration.ZERO
                                    : maxAge)
                .build();
    }

    // 허용된 요청 출처인지 확인
    private boolean isTrustedOrigin(String origin) {
        if (origin == null || origin.isBlank() || "null".equals(origin)) {
            return false;
        }

        return Arrays.stream(cookieAllowedOrigins.split(","))
                .map(String::trim)
                .anyMatch(origin::equals);
    }

    // access token 및 refresh token 재발급
    @SecurityRequirement
    @Operation(summary = "토큰 재발급", description = "Refresh Token을 이용해 Access Token을 재발급합니다.")
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResponse>> refresh(
            @CookieValue(name = REFRESH_COOKIE_NAME, required = false) String refreshToken,
            @RequestHeader(name = HttpHeaders.ORIGIN, required = false) String origin)
    {
        // 요청 출처 검증
        if(!isTrustedOrigin(origin)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        // 토큰 검증 및 재발급
        Optional<RefreshTokenService.TokenPair> result = refreshTokenService.refresh(refreshToken);

        // 재발급 실패
        if(result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .cacheControl(CacheControl.noStore())
                    .header(HttpHeaders.SET_COOKIE, createRefreshCookie(null).toString())
                    .build();
        }

        RefreshTokenService.TokenPair tokenPair = result.get();

        // 기존 세션의 남은 유효기간 계산
        Duration duration = Duration.between(LocalDateTime.now(ZoneOffset.UTC),tokenPair.expiresAt());

        // 기존 세션의 남은 유효기간 계산
        Duration remaining = Duration.between(LocalDateTime.now(ZoneOffset.UTC), tokenPair.expiresAt());

        // 새로운 refresh token
        ResponseCookie cookie = createRefreshCookie(tokenPair.refreshToken(), remaining);

        // access token 응답 생성
        RefreshResponse response = new RefreshResponse(tokenPair.accessToken());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success(response));
    }

    // 비밀번호 재설정
    @Operation(summary = "비밀번호 재설정")
    @PostMapping("/password/reset")
    public ResponseEntity<ApiResponse<Map<String, String>>> resetPassword(
            @RequestBody PasswordResetRequest request
    ) {
        authService.resetPassword(request);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(
                        Map.of("message", "비밀번호가 재설정되었습니다.")
                ));
    }
}
