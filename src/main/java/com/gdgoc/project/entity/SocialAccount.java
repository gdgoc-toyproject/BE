package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "social_accounts", uniqueConstraints = { @UniqueConstraint(name = "uq_social_provider", columnNames = {"provider", "provider_id"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SocialAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "social_account_id")
    private Long socialAccountId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SocialProvider provider;

    @Column(name = "provider_id", nullable = false, length = 255)
    private String providerId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static SocialAccount create(User user, SocialProvider provider, String providerId) {
        SocialAccount socialAccount = new SocialAccount();

        socialAccount.user = user;
        socialAccount.provider = provider;
        socialAccount.providerId = providerId;
        socialAccount.createdAt = LocalDateTime.now();

        return socialAccount;
    }
}
