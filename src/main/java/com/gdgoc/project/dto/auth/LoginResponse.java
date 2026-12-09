package com.gdgoc.project.dto.auth;

public record LoginResponse (
        Long userId,
        String email,
        String nickname,
        String accessToken
) {}
