package com.gdgoc.project.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    INVALID_CATEGORY(HttpStatus.BAD_REQUEST, "유효하지 않은 관심 분야입니다."),
    INVALID_INPUT(HttpStatus.BAD_REQUEST, "잘못된 요청입니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    INVALID_SURVEY_ANSWER(HttpStatus.BAD_REQUEST, "유효하지 않은 성향 테스트 응답입니다."),
    INVALID_PARAMETER(HttpStatus.BAD_REQUEST, "유효하지 않은 요청 파라미터입니다."),
    COURSE_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 과목을 찾을 수 없습니다."),
    SECTION_NOT_FOUND(HttpStatus.NOT_FOUND,"해당 분반을 찾을 수 없습니다."),
    RECOMMENDATION_ACCESS_DENIED(HttpStatus.FORBIDDEN, "해당 추천 결과에 접근할 권한이 없습니다."),
    RECOMMENDATION_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 추천 결과를 찾을 수 없습니다.");
    private final HttpStatus status;
    private final String message;
}
