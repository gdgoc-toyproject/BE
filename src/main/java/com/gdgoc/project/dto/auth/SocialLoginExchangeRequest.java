package com.gdgoc.project.dto.auth;

public record SocialLoginExchangeRequest (
        String code,
        String codeVerifier,
        Boolean rememberMe
) {}
