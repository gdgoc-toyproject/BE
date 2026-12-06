package com.gdgoc.project.service;

import com.gdgoc.project.client.CourseAnalysisClient;
import com.gdgoc.project.dto.AiAnalysisRequest;
import com.gdgoc.project.dto.AiAnalysisResponse;
import com.gdgoc.project.dto.AiReviewRequest;
import com.gdgoc.project.entity.CourseAnalysis;
import com.gdgoc.project.entity.CourseReview;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseRepository;
import com.gdgoc.project.repository.CourseReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseAnalysisService {

    private final CourseRepository courseRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CourseAnalysisClient courseAnalysisClient;

    // 강의평 AI 분석 요청
    public AiAnalysisResponse analyzeCourse(Long courseId) {
        // 과목 존재 여부 확인
        if(!courseRepository.existsById(courseId)) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }

        // 과목별 강의평 조회
        List<CourseReview> reviews = courseReviewRepository.findAllForAnalysis(courseId);

        // 분석할 강의평이 없는 경우
        if(reviews.isEmpty()) {
            throw new CustomException(ErrorCode.INSUFFICIENT_COURSE_DATA);
        }

        // AI 요청 데이터 구성
        List<AiReviewRequest> aiReviews = reviews.stream()
                .map(review -> new AiReviewRequest(
                        String.valueOf(review.getReviewId()),
                        review.getCourse().getCourseId(),
                        review.getSection() != null
                                ? review.getSection().getSectionId()
                                : null,
                        review.getProfessor() != null
                                ? review.getProfessor().getProfessorId()
                                : null,

                        review.getContent()
                ))
                .toList();

        AiAnalysisRequest request = new AiAnalysisRequest(aiReviews);

        // AI 서버 호출 및 결과 반환
        return courseAnalysisClient.analyze(request);
    }
}
