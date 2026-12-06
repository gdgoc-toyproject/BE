package com.gdgoc.project.service;

import com.gdgoc.project.dto.CourseListResponse;
import com.gdgoc.project.dto.CourseResponse;
import com.gdgoc.project.entity.Course;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import javax.print.attribute.standard.PageRanges;
import java.awt.print.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;

    // 과목 목록 및 검색
    @Transactional(readOnly = true)
    public CourseListResponse getCourses(
            String keyword, String category, int page, int size
    ) {
        // 페이지 요청 유효성 검사
        if (page < 0 || size < 1 || size > 100) {
            throw new CustomException(ErrorCode.INVALID_PARAMETER);
        }

        // 검색 조건 정리
        keyword = normalize(keyword);
        category = normalize(category);

        // 페이지네이션 및 정렬 설정
        Pageable pageable = PageRequest.of(page, size, Sort.by("courseId").ascending());

        // DB에서 과목 검색
        Page<Course> coursePage = courseRepository.searchCourses(keyword, category, pageable);

        List<CourseResponse> courses = coursePage
                .getContent()
                .stream()
                .map(course -> new CourseResponse(
                        course.getCourseId(),
                        course.getCourseCode(),
                        course.getCourseName(),
                        course.getCategory(),
                        course.getCredits()
                ))
                .toList();

        // 과목 목록과 페이지 정보 반환
        return new CourseListResponse(
                courses,
                coursePage.getNumber(),
                coursePage.getSize(),
                coursePage.getTotalElements(),
                coursePage.getTotalPages()
        );
    }

    // 검색어 공백 처리
    private String normalize(String value) {
        if(value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
