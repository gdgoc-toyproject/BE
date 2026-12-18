
package com.gdgoc.project.service.socialLogin;

import com.gdgoc.project.repository.UserWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "kakao",
        name = "unlink-worker-enabled",
        havingValue = "true"
)
public class KakaoUnlinkEventService {

    private final JdbcTemplate jdbcTemplate;
    private final UserWithdrawalRepository userWithdrawalRepository;
    private final PlatformTransactionManager transactionManager;
    private final OAuth2AuthorizedClientService authorizedClientService;

    @Scheduled(fixedDelay = 10000)
    public void processPendingEvents() {

        List<UnlinkEvent> events = jdbcTemplate.query("""
                SELECT social_account_id, user_id
                FROM kakao_unlink_events
                ORDER BY received_at
                """,
                (rs, rowNum) -> new UnlinkEvent(
                        rs.getLong("social_account_id"),
                        rs.getLong("user_id")
                )
        );

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        for (UnlinkEvent event : events) {
            try {
                String providerId = transactionTemplate.execute(
                        status -> processEvent(event)
                );

                if (providerId != null) {
                    authorizedClientService.removeAuthorizedClient(
                            "kakao",
                            providerId
                    );
                }

            } catch (Exception e) {
                log.error("Failed to process Kakao unlink event", e);
            }
        }
    }

    private String processEvent(UnlinkEvent event) {

        boolean userExists =
                userWithdrawalRepository.lockUser(event.userId());

        List<Long> pendingEvents = jdbcTemplate.queryForList("""
                SELECT social_account_id
                FROM kakao_unlink_events
                WHERE social_account_id = ?
                  AND user_id = ?
                FOR UPDATE
                """,
                Long.class,
                event.socialAccountId(),
                event.userId()
        );

        if (pendingEvents.isEmpty()) {
            return null;
        }

        if (!userExists) {
            deleteEvent(event);
            return null;
        }

        List<String> providerIds = jdbcTemplate.queryForList("""
                SELECT provider_id
                FROM social_accounts
                WHERE social_account_id = ?
                  AND user_id = ?
                  AND provider = 'KAKAO'
                FOR UPDATE
                """,
                String.class,
                event.socialAccountId(),
                event.userId()
        );

        if (providerIds.isEmpty()) {
            deleteEvent(event);
            return null;
        }

        boolean deleted =
                userWithdrawalRepository.deleteAccount(event.userId());

        if (!deleted) {
            throw new IllegalStateException(
                    "Failed to withdraw Kakao user"
            );
        }

        deleteEvent(event);

        log.info("Kakao unlink event processed");

        return providerIds.get(0);
    }

    private void deleteEvent(UnlinkEvent event) {
        jdbcTemplate.update("""
                DELETE FROM kakao_unlink_events
                WHERE social_account_id = ?
                  AND user_id = ?
                """,
                event.socialAccountId(),
                event.userId()
        );
    }

    private record UnlinkEvent(
            Long socialAccountId,
            Long userId
    ) {}
}
