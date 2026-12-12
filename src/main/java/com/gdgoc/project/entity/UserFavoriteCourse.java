package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_favorite_courses", uniqueConstraints = { @UniqueConstraint(name = "uq_favorite_user_section", columnNames = {"user_id", "section_id"})})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserFavoriteCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorite_id")
    private Long favoriteId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id", nullable = false)
    private CourseSection courseSection;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static UserFavoriteCourse create (User user, CourseSection courseSection) {
        UserFavoriteCourse userFavoriteCourse = new UserFavoriteCourse();
        userFavoriteCourse.user = user;
        userFavoriteCourse.courseSection = courseSection;
        userFavoriteCourse.createdAt = LocalDateTime.now();

        return userFavoriteCourse;
    }
}
