package com.gdgoc.project.dto.auth;

public record LoginRequest (
        String email,
        String password,
        boolean rememberMe
) {}
