package org.gh7035.ieumson.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum GlobalErrorCode implements ErrorCode {

    // Common
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다."),

    // Member (아직 다른 도메인에서 참조 중)
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 유저가 존재하지 않습니다."),

    // Token (security 레이어와 공유)
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "토큰이 만료되었습니다."),
    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 토큰입니다."),
    REFRESH_TOKEN_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 RefreshToken이 존재 하지 않습니다."),
    INVALID_ROLE(HttpStatus.UNAUTHORIZED, "유효하지 않은 역할입니다."),

    // Rate limit (auth + infra 공용)
    AUTH_REQUEST_RATE_LIMITED(HttpStatus.TOO_MANY_REQUESTS, "요청이 너무 많습니다. 잠시 후 다시 시도해주세요."),

    // Profile / 파일 업로드 (아직 member 미이관)
    PROFILE_IMAGE_REQUIRED(HttpStatus.BAD_REQUEST, "프로필 이미지를 업로드해주세요."),
    INVALID_PROFILE_IMAGE_TYPE(HttpStatus.BAD_REQUEST, "지원하지 않는 이미지 형식입니다."),
    PROFILE_IMAGE_SIZE_EXCEEDED(HttpStatus.BAD_REQUEST, "파일 크기는 50MB 이하여야 합니다."),
    PROFILE_IMAGE_UPLOAD_FAILED(HttpStatus.BAD_GATEWAY, "프로필 이미지 업로드에 실패했습니다."),

    // Study (아직 study 미이관)
    WORD_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 단어가 존재하지 않습니다."),
    SENTENCE_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 문장이 존재하지 않습니다."),

    // Learning (아직 progress 미이관)
    WORD_NOT_IN_TODAY_SESSION(HttpStatus.BAD_REQUEST, "오늘 학습에 배정되지 않은 단어입니다."),
    SENTENCE_NOT_IN_TODAY_SESSION(HttpStatus.BAD_REQUEST, "오늘 학습에 배정되지 않은 문장입니다."),
    LEARNING_NOT_COMPLETED(HttpStatus.BAD_REQUEST, "오늘의 학습을 모두 완료해야 합니다."),
    REVIEW_TIME_LIMIT_REQUIRED(HttpStatus.BAD_REQUEST, "복습 제한 시간을 전달해주세요."),

    // Streak
    INSUFFICIENT_GOLD(HttpStatus.BAD_REQUEST, "금조각이 부족합니다."),
    STREAK_NOT_BROKEN(HttpStatus.BAD_REQUEST, "복구할 스트릭이 없습니다."),

    // Favorite
    WORD_NOT_MASTERED(HttpStatus.BAD_REQUEST, "학습을 완료한 단어만 즐겨찾기할 수 있습니다."),
    FAVORITE_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 즐겨찾기한 단어입니다."),
    FAVORITE_NOT_FOUND(HttpStatus.NOT_FOUND, "즐겨찾기한 단어가 아닙니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();
    }
}
