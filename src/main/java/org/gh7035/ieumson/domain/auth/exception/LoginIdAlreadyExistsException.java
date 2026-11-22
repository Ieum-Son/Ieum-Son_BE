package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class LoginIdAlreadyExistsException extends BusinessException {
    public LoginIdAlreadyExistsException() {
        super(AuthErrorCode.LOGIN_ID_ALREADY_EXISTS);
    }

    public LoginIdAlreadyExistsException(Throwable cause) {
        super(AuthErrorCode.LOGIN_ID_ALREADY_EXISTS, cause);
    }
}
