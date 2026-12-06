package com.gdgoc.project.service;

import com.gdgoc.project.dto.InterestRequest;
import com.gdgoc.project.dto.InterestResponse;
import com.gdgoc.project.dto.InterestUpdateResponse;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.entity.UserInterest;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserInterestRepository;
import com.gdgoc.project.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserInterestService {

    private final UserRepository userRepository;
    private final UserInterestRepository userInterestRepository;

    // 관심 분야 저장 및 수정
    @Transactional
    public InterestUpdateResponse updateInterests(Long userId, InterestRequest request)
    {
        User user = userRepository.findById(userId).orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        List<String> interests = request.getInterests();

        // 관심 분야 유효성 검사
        if (interests == null) {
            throw new CustomException(ErrorCode.INVALID_CATEGORY);
        }

        for(String category : interests) {
            if(category == null || category.isBlank() || category.trim().length() > 50) {
                throw new CustomException(ErrorCode.INVALID_CATEGORY);
            }
        }

        // 공백 및 중복 제거
        List<String> normalizedInterests = interests.stream()
                .map(String::trim)
                .distinct()
                .toList();

        // 기존 관심 분야 삭제
        userInterestRepository.deleteAllByUser_UserId(userId);

        userInterestRepository.flush();

        // 새로운 관심 분야 생성
        List<UserInterest> newInterests = normalizedInterests.stream()
                .map(category -> new UserInterest(user, category))
                .toList();

        // 저장
        userInterestRepository.saveAll(newInterests);

        return new InterestUpdateResponse(userId, normalizedInterests);
    }

    // 관심 분야 조회
    @Transactional(readOnly = true)
    public InterestResponse getInterests(Long userId) {
        List<String> interests = userInterestRepository
                .findAllByUser_UserIdOrderByInterestIdAsc(userId)
                .stream()
                .map(UserInterest::getCategory)
                .toList();

        return new InterestResponse(interests);
    }
}


