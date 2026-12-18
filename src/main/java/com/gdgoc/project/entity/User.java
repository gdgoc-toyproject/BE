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

    @Column(nullable = true, length = 300)
    private String password;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(length = 30)
    private String major;

    @Enumerated(EnumType.STRING)
    @Column(name = "grade", length = 30)
    private Grade grade;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 회원가입 사용자 생성
    public static User create(String email, String password, String nickname, String major, Grade grade) {
        User user = new User();

        user.email = email;
        user.password = password;
        user.nickname = nickname;
        user.major = major;
        user.grade = grade;

        LocalDateTime now = LocalDateTime.now();

        user.createdAt = now;
        user.updatedAt = now;

        return user;
    }

    // 소셜 로그인 사용자 생성
    public static User createSocial(String email, String nickname) {
        return create(email, null, nickname, null, null);
    }

    // 회원 추가 정보 등록 및 수정
    public void updateProfile(String major, Grade grade) {
        this.major = major;
        this.grade = grade;
        this.updatedAt = LocalDateTime.now();
    }

    // 비밀번호 재설정
    public void changePassword(String encodedPassword) {
        this.password = encodedPassword;
        this.updatedAt = LocalDateTime.now();
    }
}
