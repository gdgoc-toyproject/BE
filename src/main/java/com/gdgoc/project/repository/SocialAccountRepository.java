package com.gdgoc.project.repository;

import com.gdgoc.project.entity.SocialAccount;
import com.gdgoc.project.entity.SocialProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SocialAccountRepository extends JpaRepository<SocialAccount, Long> {
    Optional<SocialAccount> findByProviderAndProviderId(SocialProvider provider, String providerId);

    // 사용자의 카카오 회원번호 조회
    @Query(value = """
        SELECT provider_id
        FROM social_accounts
        WHERE user_id = :userId
        AND UPPER(provider) = 'KAKAO'
        """, nativeQuery = true)
    List<String> findKakaoProviderIds(@Param("userId") Long userId);

    // 사용자의 구글 회원번호 조회
    @Query(value = """
        SELECT provider_id
        FROM social_accounts
        WHERE user_id = :userId
        AND UPPER(provider) = 'GOOGLE'
        """, nativeQuery = true)
    List<String> findGoogleProviderIds(
            @Param("userId") Long userId
    );
}
