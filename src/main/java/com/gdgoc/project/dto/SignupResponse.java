package com.gdgoc.project.dto;

public record SignupResponse (
        Long userId,
        String email,
        String nickname,
        String major,
        String gradeNum
) {}
