package com.gdgoc.project.service;

import com.gdgoc.project.repository.UserWithdrawalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserWithdrawalService {

    private final UserWithdrawalRepository userWithdrawalRepository;

    // 회원탈퇴
    @Transactional
    public boolean withdraw(Long userId) {
        return userWithdrawalRepository.deleteAccount(userId);
    }
}
