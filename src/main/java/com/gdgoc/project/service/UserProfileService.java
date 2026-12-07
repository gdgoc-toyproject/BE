package com.gdgoc.project.service;

import com.gdgoc.project.dto.UserProfileResponse;
import com.gdgoc.project.entity.SurveyAnswer;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.entity.UserProfile;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.SurveyAnswerRepository;
import com.gdgoc.project.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final SurveyAnswerService surveyAnswerService;

    private static final List<String> CATEGORIES = List.of("A", "B", "C", "D", "E", "F", "G");
    private final SurveyAnswerRepository surveyAnswerRepository;

    // 사용자 성향 분석 및 프로필 저장
    @Transactional
    public UserProfileResponse analyzeProfile(Long userId, Long answerId) {
        // 본인의 설문 응답인지 확인
        SurveyAnswer surveyAnswer = surveyAnswerRepository
                .findByAnswerIdAndUser_UserId(answerId, userId)
                .orElseThrow(() -> new CustomException(ErrorCode.SURVEY_ANSWER_NOT_FOUND));

        // 기존 분석 결과가 있으면 재사용
        Optional<UserProfile> existingProfile = userProfileRepository.findByAnswer_AnswerId(answerId);

        if (existingProfile.isPresent()) {
            return toResponse(existingProfile.get());
        }

        // 설문 원본 데이터 가져오기
        Map<String, Object> answers = surveyAnswer.getAnswers();
        Map<?, ?> preferences = requireMap(answers.get("preferences"));
        Map<?, ?> weights = requireMap(answers.get("weights"));
        Object avoidances = answers.get("avoidances");

        if (!(avoidances instanceof List<?>)) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        // 성향 점수 계산
        Map<String, BigDecimal> scores = calculateScores(preferences);
        Map<String, String> levels = calculateLevels(scores);

        // 프로필 JSON 데이터 생성
        Map<String, Object> profileData = new LinkedHashMap<>();
        profileData.put("scores", scores);
        profileData.put("levels", levels);
        profileData.put("weights", weights);
        profileData.put("avoidances", avoidances);

        // 프로필 생성
        UserProfile userProfile = new UserProfile(
                surveyAnswer.getUser(),
                surveyAnswer,
                profileData,
                null
        );

        // DB 저장
        UserProfile savedProfile = userProfileRepository.save(userProfile);
        return toResponse(savedProfile);
    }

    // A~G 기준별 성향 점수 계산
    private Map<String, BigDecimal> calculateScores(Map<?, ?> preferences) {
        Map<String, BigDecimal> scores = new LinkedHashMap<>();

        for (String category : CATEGORIES) {
            int q1 = getScore(preferences, category + "1");
            int q2 = getScore(preferences, category + "2");
            int q3 = getScore(preferences, category + "3");
            int q4 = 6 - getScore(preferences, category + "4");

            int total = q1 + q2 + q3 + q4;

            // 평균 계산 및 소수점 정리
            BigDecimal average = BigDecimal.valueOf(total)
                    .divide(BigDecimal.valueOf(4), 1, RoundingMode.HALF_UP);
            scores.put(category, average);
        }
        return scores;
    }

    // JSON
    private Map<?, ?> requireMap(Object value) {
        if (!(value instanceof Map<?, ?> map)) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }
        return map;
    }

    // 개별 문항 점수 확인
    private int getScore(Map<?, ?> preferences, String questionCode) {
        Object value = preferences.get(questionCode);

        if (!(value instanceof Number number)) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        int score = number.intValue();

        if (score < 1 || score > 5 || number.doubleValue() != score) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }
        return score;
    }

    // 사용자 최신 성향 프로필 조회
    @Transactional(readOnly = true)
    public UserProfileResponse getLatestProfile(Long userId) {
        UserProfile profile = userProfileRepository
                .findFirstByUser_UserIdOrderByAnalyzedAtDescProfileIdDesc(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.PROFILE_NOT_FOUND));

        return toResponse(profile);
    }

    // entity를 response dto로 변환
    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getProfileId(),
                profile.getUser().getUserId(),
                profile.getAnswer().getAnswerId(),
                profile.getProfileData(),
                profile.getSummary(),
                profile.getAnalyzedAt()
        );
    }

    // 기준별 성향 수준 산출
    private Map<String, String> calculateLevels(Map<String, BigDecimal> scores) {
        Map<String, String> levels = new LinkedHashMap<>();

        for (String category : CATEGORIES) {
            BigDecimal score = scores.get(category);

            if (score.compareTo(BigDecimal.valueOf(2.5)) < 0) {
                levels.put(category, "LOW");
            } else if (score.compareTo(BigDecimal.valueOf(3.6)) < 0) {
                levels.put(category, "MEDIUM");
            } else {
                levels.put(category, "HIGH");
            }
        }
        return levels;
    }
}
