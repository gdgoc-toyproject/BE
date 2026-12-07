package com.gdgoc.project.repository;

import com.gdgoc.project.entity.User;
import com.gdgoc.project.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    // 특정 설문 응답의 성향 분석 결과 조회
    Optional<UserProfile> findByAnswer_AnswerId(Long answerId);

    // 사용자의 최신 성향 프로필 조회
    Optional<UserProfile> findFirstByUser_UserIdOrderByAnalyzedAtDescProfileIdDesc(Long userId);
}
