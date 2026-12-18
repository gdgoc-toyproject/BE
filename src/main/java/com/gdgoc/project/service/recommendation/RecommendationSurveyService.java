package com.gdgoc.project.service.recommendation;

import com.gdgoc.project.dto.ai.AiRecommendationRequest;
import com.gdgoc.project.entity.UserProfile;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RecommendationSurveyService {

    private final UserProfileRepository userProfileRepository;
    private static final List<String> CATEGORIES = List.of("A", "B", "C", "D", "E", "F", "G");
    private static final Set<String> VALID_AVOIDANCES = Set.of("PRESENTATION", "TEAM_PROJECT", "WEEKLY_ASSIGNMENT", "EXAM_HEAVY", "STRICT_ATTENDANCE");

    // 저장된 설문 응답을 AI 요청 형식으로 변환
    @Transactional(readOnly = true)
    public AiRecommendationRequest createAiRequest(Long userId, Long profileId, Map<String, Object> nlpResponse) {
        // 사용자 성향 프로필 조회
        UserProfile profile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROFILE_NOT_FOUND));

        // 프로필 소유자 확인
        if (!profile.getUser().getUserId().equals(userId)) {
            throw new CustomException(
                    ErrorCode.RECOMMENDATION_ACCESS_DENIED
            );
        }

        // 설문 원본 데이터 조회
        Map<String, Object> answers = profile.getAnswer().getAnswers();
        Map<?, ?> preferences = requireMap(answers.get("preferences"));
        Map<?, ?> weights = requireMap(answers.get("weights"));
        List<String> avoidances = getAvoidances(answers.get("avoidances"));
        List<AiRecommendationRequest.Answer> aiAnswers = new ArrayList<>();
        List<AiRecommendationRequest.ImportanceAnswer> importanceWeights = new ArrayList<>();

        // 성향 테스트 28문항 변환
        int questionId = 1;

        for (String category : CATEGORIES) {
            for (int i = 1; i <= 4; i++) {
                String questionCode = category + i;
                aiAnswers.add(new AiRecommendationRequest.Answer(questionId++, getScore(preferences, questionCode)));
            }
        }

        // 중요도 7문항 변환
        int weightId = 1;

        for (String category : CATEGORIES) {
            importanceWeights.add(
                    new AiRecommendationRequest.ImportanceAnswer(
                            weightId++,
                            getScore(weights, category)
                    )
            );
        }

        // 최종 AI 요청 데이터 생성
        return new AiRecommendationRequest(userId, aiAnswers, importanceWeights, avoidances, nlpResponse);
    }

    // JSON 데이터 구조 검증
    private Map<?, ?> requireMap(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new CustomException(
                    ErrorCode.INVALID_SURVEY_ANSWER
            );
        }
        return map;
    }

    // 문항 점수 검증
    private int getScore(Map<?, ?> answers, String key) {
        Object value = answers.get(key);

        if (!(value instanceof Number number)) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        int score = number.intValue();

        if (score < 1 || score > 5
                || number.doubleValue() != score) {
            throw new CustomException(
                    ErrorCode.INVALID_SURVEY_ANSWER
            );
        }
        return score;
    }

    // 회피 항목 추출 및 검증
    private List<String> getAvoidances(Object value) {

        if (value == null) {
            return List.of();
        }

        if (!(value instanceof List<?> list)) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        List<String> result = new ArrayList<>();

        // 회피 항목 하나씩 검증
        for (Object item : list) {

            if (!(item instanceof String avoidance) || !VALID_AVOIDANCES.contains(avoidance)) {
                throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
            }

            // 중복된 항목은 추가하지 않음
            if (!result.contains(avoidance)) {
                result.add(avoidance);
            }

        }
        return result;
    }
}

