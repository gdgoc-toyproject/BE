package com.gdgoc.project.service;

import com.gdgoc.project.dto.SurveyAnswerRequest;
import com.gdgoc.project.dto.SurveyAnswerResponse;
import com.gdgoc.project.entity.SurveyAnswer;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.SurveyAnswerRepository;
import com.gdgoc.project.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SurveyAnswerService {

    private final SurveyAnswerRepository surveyAnswerRepository;
    private final UserRepository userRepository;

    private static final List<String> CATEGORIES = List.of("A", "B", "C", "D", "E", "F", "G");
    private static final Set<String> VALID_AVOIDANCE = Set.of("PRESENTATION", "TEAM_PROJECT", "WEEKLY_ASSIGNMENT", "EXAM_HEAVY", "STRICT_ATTENDANCE");

    // 성향 테스트 응답 저장
    @Transactional
    public SurveyAnswerResponse saveAnswers(Long userId, SurveyAnswerRequest request) {
        // 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));

        // 설문 응답 유효성 검사
        validatePreferences(request.getPreferences());
        validateWeights(request.getWeights());
        validateAvoidances(request.getAvoidances());

        // JSON 저장 구조 생성
        Map<String, Object> answers = new HashMap<>();

        answers.put("preferences", request.getPreferences());
        answers.put("weights", request.getWeights());
        answers.put("avoidances", request.getAvoidances());

        // 저장
        SurveyAnswer surveyAnswer = new SurveyAnswer(user, answers);
        SurveyAnswer savedAnswer = surveyAnswerRepository.save(surveyAnswer);

        return new SurveyAnswerResponse(savedAnswer.getAnswerId(), savedAnswer.getCreatedAt());
    }

    // 성향 테스트 28문항 유효성 검사
    private void validatePreferences(Map<String, Integer> preferences) {
        if(preferences == null || preferences.size() != 28) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        for(String category : CATEGORIES) {
            for(int i = 1; i<=4; i++) {
                String questionCode = category + i;
                Integer score = preferences.get(questionCode);
                validateScore(score);
            }
        }
    }

    // 중요호 7문항 유효성 검사
    private void validateWeights(Map<String, Integer> weights) {
        if(weights == null || weights.size() != 7) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        for(String category : CATEGORIES) {
            validateScore(weights.get(category));
        }
    }

    // 피하고 싶은 수업 유형 유효성 검사
    private void validateAvoidances(List<String> avoidances) {
        if(avoidances == null) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        for(String avoidance : avoidances) {
            if(avoidance == null || !VALID_AVOIDANCE.contains(avoidance)) {
                throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
            }
        }

        // 중복 선택 방지
        if(avoidances.stream().distinct().count() != avoidances.size()) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }
    }

    // 점수 범위 유효성 검사
    private void validateScore(Integer score) {
        if(score == null || score < 1 || score > 5) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }
    }
}
