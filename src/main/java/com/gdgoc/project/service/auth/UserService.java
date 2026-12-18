package com.gdgoc.project.service.auth;

import com.gdgoc.project.dto.UserInfoResponse;
import com.gdgoc.project.dto.user.UpdateProfileRequest;
import com.gdgoc.project.entity.User;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // 회원 기본 정보 조회
    @Transactional(readOnly = true)
    public UserInfoResponse getMyInfo(Long userId) {
        User user = findUser(userId);

        return UserInfoResponse.from(user);
    }

    // 회원 기본 정보 수정
    @Transactional
    public UserInfoResponse updateMyInfo(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);

        user.updateProfile(request.major(), request.grade());
        return UserInfoResponse.from(user);
    }

    // 공통 회원 조회
    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));
    }
}
