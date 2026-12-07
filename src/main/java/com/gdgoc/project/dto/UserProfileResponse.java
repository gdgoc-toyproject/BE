package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@AllArgsConstructor
public class UserProfileResponse {

    private Long profileId;
    private Long userId;
    private Long answerId;

    private Map<String, Object> profileData;

    private String summary;

    private LocalDateTime analyzedAt;
}
