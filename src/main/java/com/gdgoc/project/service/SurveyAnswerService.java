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

import java.util.Map;

@Service
@RequiredArgsConstructor
public class SurveyAnswerService {

    private final SurveyAnswerRepository surveyAnswerRepository;
    private final UserRepository userRepository;

    // 성향 테스트 응답 저장
    @Transactional
    public SurveyAnswerResponse saveAnswers(Long userId, SurveyAnswerRequest request) {
        // 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));

        // 설문 응답 가져오기
        Map<String, Object> answers = request.getAnswers();

        // 설문 응답 유효성 검사
        validateAnswers(answers);

        SurveyAnswer surveyAnswer = new SurveyAnswer(user, answers);

        // DB에 저장
        SurveyAnswer savedAnswer = surveyAnswerRepository.save(surveyAnswer);

        return new SurveyAnswerResponse(savedAnswer.getAnswerId(), savedAnswer.getCreatedAt());
    }

    // 설문 응답 유효성 검사
    private void validateAnswers(Map<String, Object> answers) {
        if(answers == null || answers.isEmpty()) {
            throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
        }

        for(Map.Entry<String, Object> entry: answers.entrySet()) {
            if(entry.getKey().isBlank() || entry.getValue() == null) {
                throw new CustomException(ErrorCode.INVALID_SURVEY_ANSWER);
            }
        }
    }
}
