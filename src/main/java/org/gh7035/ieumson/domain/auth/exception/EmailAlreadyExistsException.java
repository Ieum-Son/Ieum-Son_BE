package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class EmailAlreadyExistsException extends BusinessException {
    public EmailAlreadyExistsException() {
        super(AuthErrorCode.EMAIL_ALREADY_EXISTS);
    }

    public EmailAlreadyExistsException(Throwable cause) {
        super(AuthErrorCode.EMAIL_ALREADY_EXISTS, cause);
    }
}
