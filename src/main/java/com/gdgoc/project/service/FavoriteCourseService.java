package com.gdgoc.project.service;

import com.gdgoc.project.dto.favorite.FavoriteCourseResponse;
import com.gdgoc.project.entity.*;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseSectionRepository;
import com.gdgoc.project.repository.UserFavoriteCourseRepository;
import com.gdgoc.project.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoriteCourseService {

    private final UserRepository userRepository;
    private final CourseSectionRepository courseSectionRepository;
    private final UserFavoriteCourseRepository userFavoriteCourseRepository;

    @Transactional
    public FavoriteCourseResponse addFavorite(Long userId, Long sectionId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException(ErrorCode.USER_NOT_FOUND));

        CourseSection courseSection = courseSectionRepository.findById(sectionId)
                .orElseThrow(() -> new CustomException(ErrorCode.SECTION_NOT_FOUND));

        if (userFavoriteCourseRepository.existsByUser_UserIdAndCourseSection_SectionId(userId, sectionId)) {
            throw new CustomException(ErrorCode.DUPLICATE_FAVORITE);
        }

        // 관심 과목 객체 생성
        UserFavoriteCourse favorite = UserFavoriteCourse.create(user, courseSection);

        // DB 저장
        UserFavoriteCourse savedFavorite = userFavoriteCourseRepository.save(favorite);

        return toResponse(savedFavorite);
    }

    // DTO 변환 및 반환
    private FavoriteCourseResponse toResponse(UserFavoriteCourse favorite) {

        CourseSection section = favorite.getCourseSection();
        Course course = section.getCourse();
        Professor professor = section.getProfessor();

        return new FavoriteCourseResponse(
                favorite.getFavoriteId(),
                course.getCourseId(),
                course.getCourseName(),
                section.getSectionId(),
                section.getSectionNumber(),
                professor.getProfessorId(),
                professor.getName(),
                section.getYear(),
                section.getSemester(),
                favorite.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<FavoriteCourseResponse> getFavorites(Long userId) {
        List<UserFavoriteCourse> favorites = userFavoriteCourseRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
        List<FavoriteCourseResponse> responses = new ArrayList<>();

        for (UserFavoriteCourse favorite : favorites) {
            // 1. DTO로 변환
            FavoriteCourseResponse response = toResponse(favorite);
            // 2. responses에 추가
            responses.add(response);
        }
        // 3. responses 반환
        return responses;
    }

    @Transactional
    public void deleteFavorite(Long userId, Long sectionId) {
        // 1. 관심 과목에 등록되어 있는지 확인
        if (!userFavoriteCourseRepository.existsByUser_UserIdAndCourseSection_SectionId(userId, sectionId)) {
            throw new CustomException(ErrorCode.FAVORITE_NOT_FOUND);
        }

        // 2. 관심 과목 삭제
        userFavoriteCourseRepository.deleteByUser_UserIdAndCourseSection_SectionId(userId, sectionId);
    }
}
