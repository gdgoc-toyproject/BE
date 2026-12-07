package com.gdgoc.project.repository;

import com.gdgoc.project.entity.SurveyAnswer;
import com.gdgoc.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, Long> {
    Optional<SurveyAnswer> findByAnswerIdAndUser_UserId(Long answerId, Long userId);

    Long user(User user);
}

