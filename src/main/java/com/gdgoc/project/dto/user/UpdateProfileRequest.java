package com.gdgoc.project.dto.user;

import com.gdgoc.project.entity.Grade;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest (
        @Size(max = 30)
        String major,

        @NotNull
        Grade grade
) {}
