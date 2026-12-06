package com.gdgoc.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Map;

@Getter
@NoArgsConstructor
public class SurveyAnswerRequest {

    @Schema(
            description = "전체 성향 테스트 응답",
            example = """
                    {
                        "presentationPreference": 2,
                        "discussionPreference": 3,
                        "teamProjectPreference": 1,
                        "individualAssignmentPreference": 5,
                        "examPreference": 4,
                        "assignmentPreference": 2,
                        "professorInteractionPreference": 3,
                        "practicePreference": 4
                    }
                    """
    )
    private Map<String, Object> answers;
}
