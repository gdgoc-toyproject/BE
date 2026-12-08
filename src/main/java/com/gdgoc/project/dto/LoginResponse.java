package com.gdgoc.project.dto;

public record LoginResponse (
        Long userId,
        String email,
        String nickname
) {}
