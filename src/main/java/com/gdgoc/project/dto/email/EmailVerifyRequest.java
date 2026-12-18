package com.gdgoc.project.dto.email;

import com.gdgoc.project.entity.EmailVerificationPurpose;

public record EmailVerifyRequest(String email, EmailVerificationPurpose purpose, String code) {
}
