package com.gdgoc.project.dto.auth;

import com.gdgoc.project.entity.Grade;

public record SignupResponse (
        Long userId,
        String email,
        String nickname,
        String major,
        Grade grade
) {}
