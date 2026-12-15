package com.gdgoc.project.dto.auth;

import com.gdgoc.project.entity.SocialProvider;

public record SocialUserInfo (
        SocialProvider provider,
        String providerId,
        String email,
        boolean emailVerified,
        String nickname
) {}
