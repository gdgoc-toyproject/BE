package com.gdgoc.project.dto.email;

import com.gdgoc.project.entity.EmailVerificationPurpose;

public record EmailSendRequest(
        String email,
        EmailVerificationPurpose purpose
) {}
