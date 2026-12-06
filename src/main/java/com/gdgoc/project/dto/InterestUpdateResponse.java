package com.gdgoc.project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class InterestUpdateResponse {
    private Long userId;

    private List<String> interests;
}
