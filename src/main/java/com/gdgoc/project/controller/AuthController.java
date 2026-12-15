package com.gdgoc.project.controller;

import com.gdgoc.project.dto.auth.LoginRequest;
import com.gdgoc.project.dto.auth.LoginResponse;
import com.gdgoc.project.dto.auth.SignupRequest;
import com.gdgoc.project.dto.auth.SignupResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.gdgoc.project.dto.auth.SocialLoginExchangeRequest;
import org.springframework.http.CacheControl;

@Tag(name = "AUTH", description = "회원가입 및 로그인 API")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // 회원가입
    @SecurityRequirement
    @Operation(summary = "회원가입", description = "신규 사용자 계정을 생성합니다.")
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>> signup(@RequestBody SignupRequest request) {
        SignupResponse response = authService.signup(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    // 로그인
    @SecurityRequirement
    @Operation(summary = "로그인", description = "회원가입한 사용자가 로그인합니다.")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);

        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(response));
    }

    // 소셜 로그인 인증 코드 교환
    @SecurityRequirement
    @Operation(summary = "소셜 로그인 인증 코드 교환", description = "일회용 인증 코드를 JWT로 교환합니다.")
    @PostMapping("/social/exchange")
    public ResponseEntity<ApiResponse<LoginResponse>> exchangeSocialCode(@RequestBody SocialLoginExchangeRequest request) {
        LoginResponse response = authService.exchangeSocialCode(request);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(response));
    }
}
