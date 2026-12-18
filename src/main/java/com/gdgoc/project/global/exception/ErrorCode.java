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
    RECOMMENDATION_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 추천 결과를 찾을 수 없습니다."),
    AI_SERVER_ERROR(HttpStatus.BAD_GATEWAY, "AI 서버 통신 중 오류가 발생했습니다."),
    AI_SERVER_TIMEOUT(HttpStatus.GATEWAY_TIMEOUT, "AI 서버 응답 시간이 초과되었습니다."),
    INSUFFICIENT_COURSE_DATA(HttpStatus.UNPROCESSABLE_ENTITY, "분석에 필요한 강의평 데이터가 부족합니다."),
    ANALYSIS_NOT_FOUND(HttpStatus.NOT_FOUND, "강의 분석 결과가 존재하지 않습니다"),
    SURVEY_ANSWER_NOT_FOUND(HttpStatus.NOT_FOUND, "설문 응답을 찾을 수 없습니다."),
    PROFILE_NOT_FOUND(HttpStatus.NOT_FOUND, "성향 분석 결과를 찾을 수 없습니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다."),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "비밀번호는 영문, 숫자, 특수문자를 포함하여 8자 이상이어야 합니다."),
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
    DUPLICATE_FAVORITE(HttpStatus.CONFLICT, "이미 관심 과목에 등록된 강의입니다."),
    FAVORITE_NOT_FOUND(HttpStatus.NOT_FOUND, "등록된 관심 과목을 찾을 수 없습니다."),
    SOCIAL_LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "소셜 로그인에 실패했습니다. 다시 시도해 주세요."),
    INVALID_SOCIAL_LOGIN_CODE(HttpStatus.UNAUTHORIZED, "유효하지 않거나 만료된 인증 코드입니다. 다시 로그인해 주세요."),
    INVALID_EMAIL_VERIFICATION_CODE(HttpStatus.BAD_REQUEST, "유효하지 않거나 만료된 이메일 인증번호입니다."),
    INVALID_EMAIL_VERIFICATION_TOKEN(HttpStatus.BAD_REQUEST, "유효하지 않거나 만료된 이메일 인증 토큰입니다."),
    EMAIL_VERIFICATION_RATE_LIMIT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "인증 요청 횟수를 초과했습니다. 잠시 후 다시 시도해 주세요."),
    EMAIL_VERIFICATION_TEMPORARILY_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "이메일 인증 요청이 많습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}
