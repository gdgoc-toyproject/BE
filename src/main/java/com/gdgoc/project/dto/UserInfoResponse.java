package com.gdgoc.project.dto;

import com.gdgoc.project.entity.Grade;
import com.gdgoc.project.entity.User;

public record UserInfoResponse (
        Long userId,
        String email,
        String nickname,
        String major,
        Grade grade,
        boolean profileCompleted
) {
    public static UserInfoResponse from(User user) {
        return new UserInfoResponse(
                user.getUserId(),
                user.getEmail(),
                user.getNickname(),
                user.getMajor(),
                user.getGrade(),
                user.getGrade() != null
        );
    }
}
