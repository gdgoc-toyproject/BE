import com.gdgoc.project.service.MailService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MailServiceTest {

    @Test
    void sendsMailWithCorrectContent() {

        JavaMailSender mailSender =
                mock(JavaMailSender.class);

        MailService mailService = new MailService(mailSender);

        ReflectionTestUtils.setField(
                mailService,
                "senderEmail",
                "sender@example.invalid"
        );

        mailService.sendMail(
                "recipient@example.invalid",
                "이메일 인증 테스트",
                "테스트 내용"
        );

        ArgumentCaptor<SimpleMailMessage> captor =
                ArgumentCaptor.forClass(SimpleMailMessage.class);

        verify(mailSender).send(captor.capture());

        SimpleMailMessage sent = captor.getValue();

        assertEquals(
                "sender@example.invalid", sent.getFrom()
        );

        assertArrayEquals(
                new String[]{"recipient@example.invalid"},
                sent.getTo()
        );

        assertEquals("이메일 인증 테스트", sent.getSubject());
        assertEquals("테스트 내용", sent.getText());
    }
}