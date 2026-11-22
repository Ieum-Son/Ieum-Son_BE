package org.gh7035.ieumson.domain.auth.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.gh7035.ieumson.global.exception.ErrorCode;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum AuthErrorCode implements ErrorCode {

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "해당 이메일이 이미 사용중입니다."),
    LOGIN_ID_ALREADY_EXISTS(HttpStatus.CONFLICT, "해당 로그인 ID가 이미 사용중입니다."),
    DUPLICATE_ENTRY(HttpStatus.CONFLICT, "중복된 데이터가 존재합니다."),
    LOGIN_FAILED(HttpStatus.BAD_REQUEST, "로그인에 실패했습니다."),
    EMAIL_NOT_VERIFIED(HttpStatus.FORBIDDEN, "이메일 인증이 필요합니다."),
    PASSWORD_MISMATCH(HttpStatus.BAD_REQUEST, "비밀번호가 일치하지 않습니다."),

    EMAIL_VERIFICATION_REQUIRED(HttpStatus.FORBIDDEN, "이메일 코드 인증이 필요합니다."),
    VERIFY_CODE_EXPIRED(HttpStatus.BAD_REQUEST, "인증 코드가 만료되었습니다."),
    VERIFY_CODE_MISMATCH(HttpStatus.BAD_REQUEST, "인증 코드가 올바르지 않습니다."),
    VERIFY_EMAIL_RESEND_TOO_FAST(HttpStatus.TOO_MANY_REQUESTS, "인증 메일은 잠시 후 다시 요청해주세요."),
    AUTH_MAIL_SEND_FAILED(HttpStatus.BAD_GATEWAY, "인증 메일 전송에 실패했습니다.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();
    }
}
