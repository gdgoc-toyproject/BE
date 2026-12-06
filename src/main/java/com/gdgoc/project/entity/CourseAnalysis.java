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

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal presentationScore;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal teamProjectScore;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal assignmentWorkload;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal examDifficulty;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal courseDifficulty;

    @Column(precision = 3, scale = 2)
    private BigDecimal professorKindness;

    @Column(nullable = false)
    private Long reviewCount;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "JSON")
    private Map<String, Object> featureStatics;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private CourseSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
}
