package com.gdgoc.project.controller;

import com.gdgoc.project.dto.email.EmailSendRequest;
import com.gdgoc.project.dto.email.EmailVerifyRequest;
import com.gdgoc.project.dto.email.EmailVerifyResponse;
import com.gdgoc.project.global.ApiResponse;
import com.gdgoc.project.service.EmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "EMAIL", description = "이메일 인증 관련 API")
@RestController
@RequestMapping("/api/v1/auth/email")
@RequiredArgsConstructor
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    // 이메일 인증번호 발송
    @Operation(summary = "이메일 인증번호 발송")
    @PostMapping("/send")
    public ResponseEntity<ApiResponse<Map<String, String>>> sendCode(@RequestBody EmailSendRequest request, HttpServletRequest servletRequest) {
        emailVerificationService.sendCode(request, servletRequest.getRemoteAddr());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(Map.of("message", "인증 가능한 이메일인 경우 이메일이 발송됩니다.")));
    }

    // 이메일 인증번호 검증
    @Operation(summary = "이메일 인증번호 검증")
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<EmailVerifyResponse>> verifyCode(@RequestBody EmailVerifyRequest request, HttpServletRequest servletRequest) {
        EmailVerifyResponse response = emailVerificationService.verifyCode(request, servletRequest.getRemoteAddr());

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success(response));
    }
}
