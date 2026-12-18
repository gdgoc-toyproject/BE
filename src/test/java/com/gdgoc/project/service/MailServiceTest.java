package com.gdgoc.project.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("local")

class MailServiceTest {

    @Autowired
    private MailService mailService;

    @Test
    @EnabledIfEnvironmentVariable(named = "MAIL_TEST_TO", matches = ".+")
    void sentTestMail() {
        mailService.sendMail(
                System.getenv("MATL_TEST_TO"),
                "[UNI:FIT] 이메일 발송 테스트",
                """
                안녕하세요, UNI:FIT입니다.

                이메일 인증번호는 [123456]입니다.

                인증번호는 발급 후 5분간 유효합니다.
                """
        );
    }
}
