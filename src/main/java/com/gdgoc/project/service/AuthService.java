package com.gdgoc.project.service;

import com.gdgoc.project.dto.auth.SignupRequest;
import com.gdgoc.project.dto.auth.SignupResponse;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.global.jwt.JwtTokenProvider;
import com.gdgoc.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import com.gdgoc.project.dto.auth.LoginRequest;
import com.gdgoc.project.dto.auth.LoginResponse;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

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

        if(request.password() == null
            || request.password().isBlank()
            || request.password().length() < 8
            || request.password().getBytes(StandardCharsets.UTF_8).length > 72
            || !request.password().matches(".*[a-zA-Z].*")
            || !request.password().matches(".*[0-9].*")
            || !request.password().matches(".*[!@#$%^&*()_+=?~.-].*")) {
            throw new CustomException(ErrorCode.INVALID_PASSWORD);
        }
    }

    // 로그인
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        // 입력값 검증
        if(request == null || request.email() == null || request.email().isBlank() || request.password() == null || request.password().isBlank() ||
        request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }
        // 이메일 정규화
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // 사용자 조회
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.LOGIN_FAILED));

        // 비밀번호 검증
        if(!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new CustomException(ErrorCode.LOGIN_FAILED);
        }

        // JWT 토큰 생성
        String accessToken = jwtTokenProvider.generateAccessToken(user.getUserId());

        // 로그인 응답 반환
        return new LoginResponse(
                user.getUserId(),
                user.getEmail(),
                user.getNickname(),
                accessToken
        );
    }
}
