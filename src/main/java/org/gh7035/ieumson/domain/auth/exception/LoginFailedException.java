package org.gh7035.ieumson.domain.auth.exception;

import org.gh7035.ieumson.global.exception.BusinessException;

public class LoginFailedException extends BusinessException {
    public LoginFailedException() {
        super(AuthErrorCode.LOGIN_FAILED);
    }
}
