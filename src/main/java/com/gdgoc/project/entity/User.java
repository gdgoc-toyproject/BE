package com.gdgoc.project.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name="users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(nullable = false, length = 255, unique = true)
    private String email;

    @Column(nullable = false, length = 300)
    private String password;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(length = 30)
    private String major;

    @Column(name = "grade_num", length = 100)
    private String gradeNum;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 회원가입 사용자 생성
    public static User create(String email, String password, String nickname, String major, String gradeNum) {
        User user = new User();

        user.email = email;
        user.password = password;
        user.nickname = nickname;
        user.major = major;
        user.gradeNum = gradeNum;

        LocalDateTime now = LocalDateTime.now();

        user.createdAt = now;
        user.updatedAt = now;

        return user;
    }
}
