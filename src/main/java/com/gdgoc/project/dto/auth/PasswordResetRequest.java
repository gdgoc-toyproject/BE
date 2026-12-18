package com.gdgoc.project.dto.auth;

public record PasswordResetRequest (
        String email,
        String newPassword,
        String verificationToken
) {
    @Override
    public String toString() {
        return "PasswordResetRequest[REDACTED]";
    }
}
