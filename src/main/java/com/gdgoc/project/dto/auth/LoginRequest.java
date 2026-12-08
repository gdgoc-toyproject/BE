package com.gdgoc.project.dto;

public record LoginRequest (
        String email,
        String password
) {}
