package com.gdgoc.project.dto.email;

public record EmailVerifyResponse(String verificationToken, long expiresIn) {
    @Override
    public String toString() {
        return "EmailVerifyResponse[REDACTED]";
    }
}
