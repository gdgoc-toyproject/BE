package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "recommendation_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RecommendationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recommendationItemId;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal matchScore;

    @Column(nullable = false)
    private Integer rankOrder;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "JSON")
    private List<String> cautions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private CourseSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "professor_id")
    private Professor professor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_analysis_id", nullable = false)
    private CourseAnalysis courseAnalysis;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recommendation_id", nullable = false)
    private Recommendation recommendation;

    // 추천 과목 결과 생성
    public static RecommendationItem create(
            Recommendation recommendation,
            Course course,
            CourseSection courseSection,
            Professor professor,
            CourseAnalysis courseAnalysis,
            BigDecimal matchScore,
            Integer rankOrder,
            String reason,
            List<String> cautions
    ) {
        RecommendationItem item = new RecommendationItem();

        item.recommendation = recommendation;
        item.course = course;
        item.section = courseSection;
        item.professor = professor;
        item.courseAnalysis = courseAnalysis;
        item.matchScore = matchScore;
        item.rankOrder = rankOrder;
        item.reason = reason;
        item.cautions = cautions;

        return item;
    }
}
