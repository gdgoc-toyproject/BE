package com.gdgoc.project.dto;

public record SignupRequest (
        String email,
        String password,
        String nickname,
        String major,
        String gradeNum
) {}
