package com.gdgoc.project.service;

import com.gdgoc.project.dto.email.EmailSendRequest;
import com.gdgoc.project.dto.email.EmailVerifyRequest;
import com.gdgoc.project.dto.email.EmailVerifyResponse;
import com.gdgoc.project.entity.EmailVerification;
import com.gdgoc.project.entity.EmailVerificationPurpose;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.EmailVerificationRepository;
import com.gdgoc.project.repository.UserRepository;
import jakarta.transaction.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.mail.MailException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;

@Slf4j
@Service
public class EmailVerificationService {

    private final EmailVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final EmailVerificationCrypto crypto;
    private final MailService mailService;
    private final PlatformTransactionManager transactionManager;
    private final EmailVerificationRateLimitService rateLimitService;
    private final ThreadPoolTaskExecutor emailVerificationExecutor;

    public EmailVerificationService(EmailVerificationRepository verificationRepository,
                                    UserRepository userRepository,
                                    EmailVerificationCrypto crypto,
                                    MailService mailService,
                                    PlatformTransactionManager transactionManager,
                                    EmailVerificationRateLimitService rateLimitService,
                                    @Qualifier("emailVerificationExecutor")
                                    ThreadPoolTaskExecutor emailVerificationExecutor
    ) {
        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
        this.crypto = crypto;
        this.mailService = mailService;
        this.transactionManager = transactionManager;
        this.rateLimitService = rateLimitService;
        this.emailVerificationExecutor = emailVerificationExecutor;
    }

    // 이메일 인증번호 발급 및 발송
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public void sendCode(EmailSendRequest request, String clientIp) {
        if(request == null || request.purpose() == null) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        String email = normalizeEmail(request.email());
        EmailVerificationPurpose purpose = request.purpose();

        // 이메일 인증번호 발송 요청 제한
        if(!rateLimitService.allowSend(email, clientIp)) {
            throw new CustomException(ErrorCode.EMAIL_VERIFICATION_RATE_LIMIT_EXCEEDED);
        }

        // 백그라운드 작업 등록
        try {
            emailVerificationExecutor.execute(() -> {
                try {
                    issueAndSendCode(email, purpose);
                } catch (RuntimeException e) {
                    log.error("이메일 인증 작업 실패: {}", e.getClass().getSimpleName());
                }
            });
        } catch (TaskRejectedException e) {
            throw new CustomException(
                    ErrorCode.EMAIL_VERIFICATION_TEMPORARILY_UNAVAILABLE
            );
        }

//        TransactionTemplate transaction = new TransactionTemplate(transactionManager);
//
//        String code = transaction.execute(status -> {
//            // 인증 목적에 따른 사용자 확인
//            if (!isEligible(email, purpose)) {
//                return null;
//            }
//
//            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
//            String generatedCode = crypto.generateCode();
//            String codeHash = crypto.hashCode(email, purpose, generatedCode);
//
//            // 최초 인증 요청인 경우 레코드 생성
//            verificationRepository.insertIfAbsent(email, purpose.name(), codeHash, now);
//
//            // 인증 레코드 잠금 및 조회
//            EmailVerification verification = verificationRepository.findByEmailAndPurpose(email, purpose)
//                    .orElseThrow(() -> new CustomException(ErrorCode.INTERNAL_SERVER_ERROR));
//
//            LocalDateTime issuedAt = LocalDateTime.now(ZoneOffset.UTC);
//
//            // 60초 이내 재발송 제한
//            if(!verification.canResend(issuedAt)) {
//                return null;
//            }
//
//            // 인증번호 발급 및 기존 인증 토큰 무효화
//            verification.issueCode(codeHash, issuedAt);
//
//            return generatedCode;
//        });
//
//        // 발송 대상이 아니거나 재발송 제한에 해당
//        if(code == null) {
//            return;
//        }
//
//        String subject = purpose == EmailVerificationPurpose.SIGNUP
//                ? "[UNI:FIT] 회원가입 인증번호 안내"
//                : "[UNI:FIT] 비밀번호 재설정 인증번호 안내";
//
//        String content = """
//                안녕하세요, UNI:FIT입니다.
//
//                이메일 인증번호는 [%s]입니다.
//
//                인증번호는 발급 후 5분간 유효합니다.
//                """.formatted(code);
//
//        // DB 트랜잭션 완료 후 메일 발송
//        try {
//            mailService.sendMail(email, subject, content);
//        } catch (MailException e) {
//            log.warn("이메일 인증 메일 발송 실패: {}", e.getClass().getSimpleName());
//        }
    }

    // 백그라운드 인증번호 발급 및 메일 발송
    private void issueAndSendCode(String email, EmailVerificationPurpose purpose) {
        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        String code = transaction.execute(status -> {

            // 인증 목적에 따른 사용자 확인
            if(!isEligible(email, purpose)) {
                return null;
            }

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

            String generatedCode = crypto.generateCode();
            String codeHash = crypto.hashCode(email, purpose, generatedCode);

            // 최초 인증 요청인 경우 레코드 생성
            verificationRepository.insertIfAbsent(email, purpose.name(),codeHash, now);

            // 인증 레코드 잠금 및 조회

            EmailVerification verification =
                    verificationRepository
                            .findByEmailAndPurpose(email, purpose)
                            .orElseThrow(() -> new CustomException(
                                    ErrorCode.INTERNAL_SERVER_ERROR
                            ));

            LocalDateTime issuedAt =
                    LocalDateTime.now(ZoneOffset.UTC);

            // 60초 이내 재발송 제한
            if(!verification.canResend(issuedAt)) {
                return null;
            }

            // 인증번호 발급 및 기존 인증 토큰 무효화
            verification.issueCode(codeHash, issuedAt);

            return generatedCode;
        });

        // 발송 대상이 아니거나 재발송 제한에 해당
        if(code == null) {
            return;
        }

        String subject = purpose == EmailVerificationPurpose.SIGNUP
                ? "[UNI:FIT] 회원가입 인증번호 안내"
                : "[UNI:FIT] 비밀번호 재설정 인증번호 안내";

        String content = """
            안녕하세요, UNI:FIT입니다.

            이메일 인증번호는 [%s]입니다.

            인증번호는 발급 후 5분간 유효합니다.
            """.formatted(code);

        // DB 트랜잭션 완료 후 메일 발송
        try {
            mailService.sendMail(email, subject, content);

            log.info("이메일 인증 메일 SMTP 발송 요청 완료");

        } catch (MailException e) {
            log.warn("이메일 인증 메일 발송 실패: {}",
                    e.getClass().getSimpleName());
        }
    }


    // 이메일 인증번호 검증
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public EmailVerifyResponse verifyCode(EmailVerifyRequest request, String clientIp) {
        if(request == null || request.purpose() == null) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }

        String email = normalizeEmail(request.email());
        EmailVerificationPurpose purpose = request.purpose();

        // 이메일 비밀번호 검증 요청 제한
        if(!rateLimitService.allowVerify(email, clientIp)) {
            throw new CustomException(ErrorCode.EMAIL_VERIFICATION_RATE_LIMIT_EXCEEDED);
        }

        // 인증번호 형식 검증
        if(request.code() == null
            || !request.code().matches("[0-9]{6}")) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_CODE);
        }

        TransactionTemplate transaction = new TransactionTemplate(transactionManager);

        EmailVerifyResponse response = transaction.execute(status -> {
            if(!isEligible(email, purpose)) {
                return null;
            }

            EmailVerification verification = verificationRepository.findByEmailAndPurpose(email, purpose)
                    .orElse(null);

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

            // 인증 상태 검증
            if(verification == null
                || verification.isCodeExpired(now)
                || verification.isAttemptsExceeded()
                || verification.isVerified()) {
                return null;
            }

            // 인증번호 불일치
            if(!crypto.matchesCode(email, purpose, request.code(), verification.getCodeHash())) {
                verification.increaseFailedAttempts();
                return null;
            }

            // 인증 성공 및 일회용 토큰 발급
            String token = crypto.generateToken();
            verification.verify(crypto.hashToken(token), now);

            return new EmailVerifyResponse(token, 600);
        });

        // 트랜잭션 종료 후 예외 발생
        if(response == null) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_CODE);
        }
        return response;
    }

    // 회원가입 또는 비밀번호 재설정 시 인증 토큰 소비
    @Transactional(propagation = Propagation.MANDATORY)
    public void consumeToken(String email, EmailVerificationPurpose purpose, String token) {
        String normalizedEmail = normalizeEmail(email);

        if(purpose == null || token == null || !token.matches("[A-Za-z0-9_-]{43}")) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN);
        }

        EmailVerification verification = verificationRepository.findByEmailAndPurpose(normalizedEmail, purpose)
                .orElseThrow(() -> new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN));

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // 인증 완료 및 토큰 상태 확인
        if(!verification.isVerified() || verification.getTokenHash() == null || verification.isConsumed() || verification.isTokenExpired(now)) {
            throw new CustomException(ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN);
        }

        String calculatedHash = crypto.hashToken(token);

        boolean matches = MessageDigest.isEqual(calculatedHash.getBytes(StandardCharsets.US_ASCII),
                verification.getTokenHash()
                        .getBytes(StandardCharsets.US_ASCII));

        if (!matches) {
            throw new CustomException(
                    ErrorCode.INVALID_EMAIL_VERIFICATION_TOKEN
            );
    }
        // 일회용 인증 토큰 사용 완료
           verification.consume(now);
}

// 인증 목적에 따른 회원 상태 검증
private boolean isEligible(String email, EmailVerificationPurpose purpose) {
    if(purpose == EmailVerificationPurpose.SIGNUP) {
        return !userRepository.existsByEmail(email);
    }

    // 비밀번호가 설정된 기존 회원만 재설정 가능
    return userRepository.findByEmail(email)
            .filter(user -> user.getPassword() != null
            && !user.getPassword().isBlank())
            .isPresent();
    }

    // 기존 AuthService와 동일한 이메일 정규화
    private String normalizeEmail(String email) {
        if(email == null
                || email.isBlank()
                || email.trim().length() > 255
                || !email.trim().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
        )) {
            throw new CustomException(ErrorCode.INVALID_INPUT);
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
