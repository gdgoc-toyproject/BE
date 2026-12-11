package com.gdgoc.project.service;

import com.gdgoc.project.dto.CourseDetailResponse;
import com.gdgoc.project.dto.CourseListResponse;
import com.gdgoc.project.dto.CourseResponse;
import com.gdgoc.project.dto.CourseSectionResponse;
import com.gdgoc.project.entity.Course;
import com.gdgoc.project.entity.CourseAnalysis;
import com.gdgoc.project.global.exception.CustomException;
import com.gdgoc.project.global.exception.ErrorCode;
import com.gdgoc.project.repository.CourseRepository;
import com.gdgoc.project.repository.CourseReviewRepository;
import com.gdgoc.project.repository.CourseSectionRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import com.gdgoc.project.dto.CourseSectionDetailResponse;
import com.gdgoc.project.dto.CourseAnalysisResponse;
import com.gdgoc.project.entity.CourseSection;
import com.gdgoc.project.entity.Professor;
import com.gdgoc.project.repository.CourseAnalysisRepository;
import javax.print.attribute.standard.PageRanges;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CourseSectionRepository courseSectionRepository;
    private final CourseAnalysisRepository courseAnalysisRepository;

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

    // 과목 상세 조회 API
    @Transactional(readOnly = true)
    public CourseDetailResponse getCourseDetail(Long courseId) {
        // 과목 존재 여부 확인
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new CustomException(ErrorCode.COURSE_NOT_FOUND));

        // 평균 평점 조회
        Double averageRating = courseReviewRepository.findAverageRatingByCourseId(courseId);

        Long reviewCount = courseReviewRepository.countByCourse_CourseId(courseId);

        BigDecimal roundedRating = averageRating == null
                ? null
                : BigDecimal.valueOf(averageRating)
                  .setScale(2, RoundingMode.HALF_UP);

        return new CourseDetailResponse(
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getDescription(),
                course.getCategory(),
                course.getCredits(),
                roundedRating,
                reviewCount
        );
    }

    // 과목별 분반 목록 조회
    @Transactional(readOnly = true)
    public List<CourseSectionResponse> getCourseSections(
            Long courseId, Integer year, Integer semester
    ) {
        // 연도 유효성 검사
        if (year != null && (year < 1 || year > 9999)) {
            throw new CustomException(
                    ErrorCode.INVALID_PARAMETER
            );
        }

        // 학기 유효성 검사
        if (semester != null && (semester < 1 || semester > 2)) {
            throw new CustomException(
                    ErrorCode.INVALID_PARAMETER
            );
        }

        if(!courseRepository.existsById(courseId)) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }

        return courseSectionRepository
                .findSectionByCourseId(courseId, year, semester)
                .stream()
                .map(section -> new CourseSectionResponse(
                        section.getSectionId(),
                        section.getCourse().getCourseId(),
                        section.getProfessor().getProfessorId(),
                        section.getProfessor().getName(),
                        section.getYear(),
                        section.getSemester(),
                        section.getSectionNumber()
                ))
                .toList();

    }

    // 분반 상세 조회 API
    @Transactional(readOnly = true)
    public CourseSectionDetailResponse getSectionDetail(Long courseId, Long sectionId) {
        // 과목 존재 여부 확인
        if(!courseRepository.existsById(courseId)) {
            throw new CustomException(ErrorCode.COURSE_NOT_FOUND);
        }

        // 분반 상세 정보 조회
        CourseSection section = courseSectionRepository
                .findSectionDetail(courseId, sectionId)
                .orElseThrow(() -> new CustomException(ErrorCode.SECTION_NOT_FOUND));

        Course course = section.getCourse();
        Professor professor = section.getProfessor();
        Long professorId = professor != null
                ? professor.getProfessorId()
                : null;

        // 분반별 AI 분석 결과 조회
        Optional<CourseAnalysis> analysisResult;

        if(professorId != null) {
            analysisResult = courseAnalysisRepository
                    .findByCourse_CourseIdAndSection_SectionIdAndProfessor_ProfessorIdAndAnalysisScope(
                            courseId, sectionId, professorId, "section"
                    );
        } else {
            analysisResult = courseAnalysisRepository
                    .findByCourse_CourseIdAndSection_SectionIdAndProfessorIsNullAndAnalysisScope(
                            courseId, sectionId, "section"
                    );
        }

        CourseAnalysisResponse analysis = analysisResult
                .map(result -> new CourseAnalysisResponse(
                        result.getCourseAnalysisId(),
                        result.getCourse().getCourseId(),
                        result.getSection().getSectionId(),
                        result.getProfessor() != null
                                ? result.getProfessor().getProfessorId()
                                : null,
                        result.getAnalysisScope(),
                        result.getReviewCount(),
                        result.getAnalyzedReviewCount(),
                        result.getInsufficientData(),
                        result.getScores(),
                        result.getAvoidanceCounts(),
                        result.getFeatureStatics(),
                        result.getAnalyzedAt()
                ))
                .orElse(null);

        // 분반 상세 응답 반환
        return new CourseSectionDetailResponse(
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getDescription(),
                course.getCategory(),
                course.getCredits(),

                section.getSectionId(),
                section.getYear(),
                section.getSemester(),
                section.getSectionNumber(),

                professorId,
                professor != null
                    ? professor.getName()
                    : null,
                professor != null
                    ? professor.getDepartment()
                    : null,

                analysis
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
