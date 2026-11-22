package org.gh7035.ieumson.global.exception;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TokenException extends BusinessException {

    public TokenException(ErrorCode errorCode) {
        super(errorCode);
    }

    public TokenException(ErrorCode errorCode, Throwable cause) {
        super(errorCode, cause);
        log.error("[TokenException] {} | cause: {}", errorCode.getMessage(), cause.getMessage(), cause);
    }
}
