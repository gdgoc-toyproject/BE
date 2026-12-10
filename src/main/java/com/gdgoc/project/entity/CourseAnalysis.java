package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "course_analysis")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CourseAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseAnalysisId;

    @Column(nullable = false, length = 20)
    private String analysisScope;

    @Column(nullable = false)
    private Long reviewCount;

    @Column(nullable = false)
    private Long analyzedReviewCount;

    @Column(nullable = false)
    private Boolean insufficientData;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "JSON")
    private Map<String, BigDecimal> scores;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "avoidance_counts", columnDefinition = "JSON")
    private Map<String, Integer> avoidanceCounts;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "JSON")
    private Map<String, Object> featureStatics;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private CourseSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professor_id", nullable = false)
    private Professor professor;

    // 분석 결과 생성
    public static CourseAnalysis create(
            Course course,
            CourseSection section,
            Professor professor,
            String analysisScope,
            Long reviewCount,
            Long analyzedReviewCount,
            Boolean insufficientData,
            Map<String, BigDecimal> scores,
            Map<String, Integer> avoidanceCounts,
            Map<String, Object> featureStatics
    ) {
        CourseAnalysis analysis = new CourseAnalysis();

        analysis.course = course;
        analysis.section = section;
        analysis.professor = professor;
        analysis.analysisScope = analysisScope;

        analysis.update(
                professor,
                reviewCount,
                analyzedReviewCount,
                insufficientData,
                scores,
                avoidanceCounts,
                featureStatics);

        return analysis;
    }

    // 기존 분석 결과 갱신
    public void update(Professor professor, Long reviewCount, Long analyzedReviewCount, Boolean insufficientData, Map<String, BigDecimal> scores, Map<String, Integer> avoidanceCounts, Map<String, Object> featureStatics)
    {
        this.professor = professor;
        this.reviewCount = reviewCount;
        this.analyzedReviewCount = analyzedReviewCount;
        this.insufficientData = insufficientData;
        this.scores = scores;
        this.featureStatics = featureStatics;
        this.avoidanceCounts = avoidanceCounts;
        this.analyzedAt = LocalDateTime.now();
    }
}