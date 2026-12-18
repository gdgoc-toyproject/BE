
package com.gdgoc.project.service.course;

import com.gdgoc.project.dto.CourseReviewResponse;
import com.gdgoc.project.dto.CourseReviewListResponse;
import com.gdgoc.project.entity.CourseReview;
import com.gdgoc.project.entity.CourseSection;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseRepository;
import com.gdgoc.project.repository.CourseReviewRepository;
import com.gdgoc.project.repository.CourseSectionRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseReviewService {

    private final CourseRepository courseRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CourseSectionRepository courseSectionRepository;

    // 강의 리뷰 목록 조회 API
    @Transactional(readOnly = true)
    public CourseReviewListResponse getCourseReviews(
            Long courseId,
            Long sectionId,
            int page,
            int size
    ) {

        // 요청 파라미터 유효성 검사
        if (page < 0 || size < 1 || size > 100
                || courseId < 1
                || (sectionId != null && sectionId < 1)) {

            throw new CustomException(
                    ErrorCode.INVALID_PARAMETER
            );
        }

        // 과목 존재 여부 확인
        if (!courseRepository.existsById(courseId)) {
            throw new CustomException(
                    ErrorCode.COURSE_NOT_FOUND
            );
        }

        // 분반 존재 여부 및 소속 과목 확인
        if (sectionId != null) {

            CourseSection section =
                    courseSectionRepository.findById(sectionId)
                            .orElseThrow(() ->
                                    new CustomException(
                                            ErrorCode.SECTION_NOT_FOUND
                                    )
                            );

            if (!section.getCourse().getCourseId().equals(courseId)) {
                throw new CustomException(
                        ErrorCode.SECTION_NOT_FOUND
                );
            }
        }

        // 페이지네이션 및 최신순 정렬
        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("reviewId")
                )
        );

        // 강의 리뷰 목록 조회
        Page<CourseReview> reviewPage =
                courseReviewRepository.findCourseReviews(
                        courseId,
                        sectionId,
                        pageable
                );

        // Entity를 DTO로 변환
        List<CourseReviewResponse> reviews =
                reviewPage.getContent()
                        .stream()
                        .map(review -> new CourseReviewResponse(
                                review.getReviewId(),
                                review.getCourse().getCourseId(),
                                review.getSection() != null
                                    ? review.getSection().getSectionId()
                                        : null,
                                review.getProfessor().getProfessorId(),
                                review.getProfessor().getName(),
                                review.getContent(),
                                review.getRating(),
                                review.getCreatedAt(),
                                review.getUpdatedAt()
                        ))
                        .toList();

        return new CourseReviewListResponse(
                reviews,
                reviewPage.getNumber(),
                reviewPage.getSize(),
                reviewPage.getTotalElements(),
                reviewPage.getTotalPages()
        );
    }
}
