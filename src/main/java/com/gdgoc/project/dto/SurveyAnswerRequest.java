package com.gdgoc.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Getter
@NoArgsConstructor
public class SurveyAnswerRequest {

    @Schema(
            description = "성향 테스트 28문항 응답 (각 1~5점)",
            example = """
                    {
                        "A1": 2, "A2": 1, "A3": 2, "A4": 5,
                        "B1": 4, "B2": 3, "B3": 4, "B4": 2,
                        "C1": 5, "C2": 4, "C3": 4, "C4": 1,
                        "D1": 3, "D2": 4, "D3": 3, "D4": 2,
                        "E1": 3, "E2": 4, "E3": 3, "E4": 2,
                        "F1": 2, "F2": 2, "F3": 3, "F4": 4,
                        "G1": 5, "G2": 4, "G3": 5, "G4": 1
                    }
                    """
    )
    private Map<String, Integer> preferences;

    @Schema(
            description = "기준별 중요도 7문항 응답 (각 1~5점)",
            example = """
                    {
                        "A": 5,
                        "B": 3,
                        "C": 4,
                        "D": 2,
                        "E": 3,
                        "F": 5,
                        "G": 4
                    }
                    """
    )
    private Map<String, Integer> weights;

    @Schema(
            description = "피하고 싶은 수업 유형 목록. 없으면 빈 배열",
            example = """
                    ["PRESENTATION", "TEAM_PROJECT"]
                    """
    )
    private List<String> avoidances;
}
