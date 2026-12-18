package com.gdgoc.project.dto.auth;

import com.gdgoc.project.entity.Grade;

public record SignupRequest (
        String email,
        String password,
        String nickname,
        String major,
        Grade grade,
        String verificationToken
) {
    @Override
    public String toString() {
        return "SignupRequest[REDACTED]";
    }
}
