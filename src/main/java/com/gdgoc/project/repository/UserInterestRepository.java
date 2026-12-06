package com.gdgoc.project.repository;

import com.gdgoc.project.entity.UserInterest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserInterestRepository extends JpaRepository<UserInterest, Long> {

    List<UserInterest> findAllByUser_UserIdOrderByInterestIdAsc(Long userId);

    void deleteAllByUser_UserId(Long userId);
}
