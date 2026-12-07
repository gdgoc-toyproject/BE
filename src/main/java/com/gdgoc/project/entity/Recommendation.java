package com.gdgoc.project.entity;

import ch.qos.logback.core.pattern.color.GreenCompositeConverter;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendationId;

    @Column(nullable = false, length = 50)
    private String status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    private UserProfile profile;

    // 추천 결과 생성
    public static Recommendation create(User user, UserProfile profile) {
        Recommendation recommendation = new Recommendation();
        LocalDateTime now = LocalDateTime.now();

        recommendation.user = user;
        recommendation.profile = profile;
        recommendation.status = "COMPLETED";
        recommendation.createdAt = now;
        recommendation.updatedAt = now;
        recommendation.completedAt = now;

        return recommendation;
    }


}
