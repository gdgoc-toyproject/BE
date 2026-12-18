package com.gdgoc.project.service.auth;

import com.gdgoc.project.dto.auth.*;
import com.gdgoc.project.entity.EmailVerificationPurpose;
import com.gdgoc.project.entity.LoginSession;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.global.jwt.JwtTokenProvider;
import com.gdgoc.project.repository.UserRepository;
import com.gdgoc.project.service.EmailVerificationService;
import com.gdgoc.project.service.socialLogin.SocialLoginCodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final SocialLoginCodeService socialLoginCodeService;
    private final LoginSessionService loginSessionService;
    private final RefreshTokenService refreshTokenService;
    private final EmailVerificationService emailVerificationService;

    public record LoginResult(LoginResponse response, String refreshToken) {
        @Override
        public String toString() {
            return "LoginResult[REDACTED]";
        }
    }

    // 회원가입
    @Transactional
    public SignupResponse signup(SignupRequest request) {
        // 입력값 검증
        validateSignup(request);

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 이메일 중복 확인
        if(userRepository.existsByEmail(email)) {
            throw new CustomException(ErrorCode.DUPLICATE_EMAIL);
        }

        // 이메일 인증 토큰 검증 및 사용 처리
        emailVerificationService.consumeToken(email, EmailVerificationPurpose.SIGNUP, request.verificationToken());

        // 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.password());

        // 사용자 생성
        User user = User.create(email, encodedPassword, request.nickname().trim(), request.major(), request.grade());

        // DB 저장
        User savedUser = userRepository.save(user);

        // 응답 반환
        return new SignupResponse(savedUser.getUserId(), savedUser.getEmail(), savedUser.getNickname(), savedUser.getMajor(), savedUser.getGrade());
    }

    // 회원가입 입력값 검증
    private void validateSignup(SignupRequest request) {
        if(request == null
            || request.email() == null
            || request.email().isBlank()
            || request.email().trim().length() > 255
            || !request.email().trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
            || request.nickname() == null
            || request.nickname().isBlank()
            || request.nickname().trim().length() > 50
            || (request.major() != null
                && request.major().length() > 30)
            || request.grade() == null) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        // 공통 비밀번호 검증
        validatePassword(request.password());
    }

    // 로그인
    @Transactional
    public LoginResult login(LoginRequest request) {
        // 입력값 검증
        if(request == null || request.email() == null || request.email().isBlank() || request.password() == null || request.password().isBlank() ||
        request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }
        // 이메일 정규화
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // 사용자 조회
        User user = userRepository.findByEmailForUpdate(email)
                .orElseThrow(() -> new CustomException(ErrorCode.LOGIN_FAILED));

        // 소셜 회원의 비밀번호 로그인 차단 및 비밀번호 검증
        if(user.getPassword() == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }

//        // 로그인 세션 생성
//        String sessionId = loginSessionService.createSession(user);
//
//        // JWT 토큰 생성
//        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId(), sessionId);
//
//        // 로그인 응답 반환
//        return new LoginResponse(
//                user.getUserId(),
//                user.getEmail(),
//                user.getNickname(),
//                accessToken
//        );
        return createLoginResult(user, Boolean.TRUE.equals(request.rememberMe()));
    }

    // 소셜 로그인 인증 코드 교환
    @Transactional
    public LoginResult exchangeSocialCode(SocialLoginExchangeRequest request) {
        // 입력값 검증
        if(request == null || request.code() == null || request.code().isBlank() || request.code().length() != 43 || request.codeVerifier() == null || request.codeVerifier().isBlank()) {
            throw new CustomException(ErrorCode.INVALID_SOCIAL_LOGIN_CODE);
        }

        // 일회용 인증 코드 검증 및 사용 처리
        Long userId = socialLoginCodeService.consume(request.code(), request.codeVerifier());

        // 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.SOCIAL_LOGIN_FAILED));

//        // 로그인 세션 생성
//        String sessionId = loginSessionService.createSession(user);
//
//        // UNI:FIT 자체 JWT 발급
//        String accessToken = jwtTokenProvider.generateAccessToken(userId, sessionId);
//
//        // 로그인 응답 반환
//        return new LoginResponse(user.getUserId(), user.getEmail(), user.getNickname(), accessToken);
          return createLoginResult(user, Boolean.TRUE.equals(request.rememberMe()));
    }

    // 로그인 세션 및 토큰 발급
    private LoginResult createLoginResult(User user, boolean rememberMe) {
        // 로그인 유지 여부에 따른 세션 생성
        LoginSession session = loginSessionService.createSession(user, rememberMe);

        // access token 발급
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId(), session.getSessionId());

        // 로그인 유지 선택 시 refresh token 발급
        String refreshToken = null;

        if(rememberMe) {
            refreshToken = refreshTokenService.issueInitial(session);
        }

        // 기존 로그인 응답 생성
        LoginResponse response = new LoginResponse(user.getUserId(), user.getEmail(), user.getNickname(), accessToken);
        return new LoginResult(response, refreshToken);
    }

    private void validatePassword(String password) {
        if(password == null
                || password.isBlank()
                || password.length() < 8
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || !password.matches(".*[a-zA-Z].*")
                || !password.matches(".*[0-9].*")
                || !password.matches(".*[!@#$%^&*()_+=?~.-].*")) {
            throw new CustomException(ErrorCode.INVALID_PASSWORD);
        }
    }

    // 비밀번호 재설정
    @Transactional
    public void resetPassword(PasswordResetRequest request) {
        // 입력값 검증
        if (request == null
                || request.email() == null
                || request.email().isBlank()
                || request.email().trim().length() > 255
                || !request.email().trim()
                .matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        // 인증 토큰 형식 검증
        if(request.verificationToken() == null
            || !request.verificationToken()
                .matches("[A-Za-z0-9_-]{43}")) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN);
        }

        // 이메일 정규화
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 새 비밀번호 검증
        validatePassword(request.newPassword());

        // 사용자 잠금 조회
        User user = userRepository.findByEmailForUpdate(email)
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN));

        // 소셜 로그인 전용 계정의 비밀번호 재설정 차단
        if(user.getPassword() == null
            || user.getPassword().isBlank()) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN);
        }

        // 비밀번호 재설정 인증 토큰 검증 및 사용 처리
        emailVerificationService.consumeToken(email, EmailVerificationPurpose.PASSWORD_RESET, request.verificationToken());

        // 새로운 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.newPassword());

        // 비밀번호 변경
        user.changePassword(encodedPassword);

        // 기존 로그인 세션 전체 폐기
        loginSessionService.revokeAllSessions(user.getUserId());
    }
}
