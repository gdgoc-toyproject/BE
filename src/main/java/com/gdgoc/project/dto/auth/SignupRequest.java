package com.gdgoc.project.dto.auth;

public record SignupRequest (
        String email,
        String password,
        String nickname,
        String major,
        String gradeNum
) {}
