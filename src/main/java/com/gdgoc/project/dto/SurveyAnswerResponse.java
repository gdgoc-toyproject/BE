package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class SurveyAnswerResponse {
    private Long answerId;
    private LocalDateTime createdAt;
}
